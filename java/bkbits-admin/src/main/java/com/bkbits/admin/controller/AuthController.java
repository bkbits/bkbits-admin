package com.bkbits.admin.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.bkbits.admin.AdminParamConstants;
import com.bkbits.admin.config.BkbitsAdminProperties;
import com.bkbits.admin.constants.ParamConstants;
import com.bkbits.admin.sys.pojo.LoginDTO;
import com.bkbits.admin.sys.pojo.LoginInfoVO;
import com.bkbits.admin.sys.pojo.ModifyMyPasswordDTO;
import com.bkbits.admin.sys.pojo.RegisterDTO;
import com.bkbits.admin.sys.service.ParamService;
import com.bkbits.admin.sys.service.PermissionService;
import com.bkbits.admin.sys.service.UserService;
import com.bkbits.auth.LoginUser;
import com.bkbits.auth.LoginUtil;
import com.bkbits.core.ErrorCodes;
import com.bkbits.core.Result;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.User;
import com.bkbits.encrypt.IPasswordEncrypt;
import com.bkbits.encrypt.PasswordCheckResult;
import com.bkbits.encrypt.PasswordChecker;
import com.bkbits.logging.constants.LogConstants;
import com.bkbits.logging.dbo.LogLogin;
import com.bkbits.logging.util.LogUtil;
import com.bkbits.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.noear.solon.annotation.*;
import org.noear.solon.core.exception.StatusException;
import org.noear.solon.core.handle.Context;
import org.noear.solon.validation.annotation.Valid;
import org.noear.solon.validation.annotation.Validated;

import java.time.LocalDateTime;

/**
 * 认证控制器。
 */
@Slf4j
@Api("认证接口")
@Controller
@Mapping("/api")
@Valid
public class AuthController implements AdminParamConstants, BaseConstants {
    @Inject
    private IPasswordEncrypt passwordEncrypt;

    @Inject
    private ParamService paramService;

    @Inject
    private UserService userService;

    @Inject
    private PermissionService permissionService;

    @Inject
    private BkbitsAdminProperties adminProperties;

    @ApiOperation(value = "获取rsa公钥", notes = "如果平台设置禁用rsa加密，该接口返回404错误")
    @Get
    @SaIgnore
    @Mapping("/publicKey")
    public Result<String> publicKey() {
        String publicKey = passwordEncrypt.getPublicKey();
        if (publicKey == null) {
            return Result.fail(404, "公钥不存在");
        }
        return Result.ok(publicKey);
    }

    @ApiOperation("登录")
    @Post
    @SaIgnore
    @Mapping("/login")
    public Result<LoginUser> login(
            @Validated @Body LoginDTO loginDTO
    ) {
        long startTime = System.currentTimeMillis();
        Context context = Context.current();
        String ip = context.realIp();
        String userAgent = context.userAgent();
        String failReason = null;
        String loginUserId = null;
        boolean succeed = false;

        try {
            String userName = StringUtil.trim(loginDTO.getUsername());
            User user = null;
            if (StringUtil.isNotEmpty(userName)) {
                user = userService.getByUserName(userName);
            }

            if (user == null && adminProperties.isLoginByPhone() &&
                    paramService.getBoolean(PARAM_LOGIN_PHONE, PARAM_LOGIN_PHONE_DEFAULT)) {
                user = userService.getByPhone(loginDTO.getPhone());
            }

            if (user == null && adminProperties.isLoginByEmail() &&
                    paramService.getBoolean(PARAM_LOGIN_EMAIL, PARAM_LOGIN_EMAIL_DEFAULT)) {
                user = userService.getByEmail(loginDTO.getEmail());
            }

            if (user == null) {
                failReason = "用户不存在或密码错误";
                return Result.fail(failReason);
            }

            if (!StringUtil.equals(user.getStatus(), STATUS_ENABLED)) {
                failReason = "用户被停用";
                return Result.fail(failReason);
            }

//            if (paramService.getBoolean(PARAM_LOGIN_CAPTCHA, PARAM_LOGIN_CAPTCHA_DEFAULT)) {
//                //TODO: 验证码验证
//            }

            String password = passwordEncrypt.decrypt(loginDTO.getPassword());
            if (!passwordEncrypt.match(password, user.getPassword())) {
                failReason = "用户不存在或密码错误";
                return Result.fail(failReason);
            }

            LoginUser loginUser = LoginUtil.login(
                    LoginUser.builder()
                            .userId(user.getUserId())
                            .userName(user.getUserName())
                            .loginTime(LocalDateTime.now())
                            .ip(ip)
                            .device("pc")
                            .deptId(user.getLastDeptId())
                            .build());

            succeed = true;
            loginUserId = user.getUserId();
            return Result.ok(loginUser);
        } catch (RuntimeException e) {
            failReason = e.getMessage();
            throw e;
        } finally {
            recordLoginLog(succeed, failReason, ip, userAgent, startTime, loginUserId);
        }
    }

    @ApiOperation("注册")
    @Post
    @SaIgnore
    @Mapping("/register")
    public Result<Void> register(@Validated @Body RegisterDTO registerDTO) {
        if (!paramService.getBoolean(ParamConstants.PARAM_SYS_REGISTER, false)) {
            throw new StatusException(
                    "系统未启用注册功能",
                    ErrorCodes.HTTP_METHOD_NOT_ALLOWED
            );
        }
        String userName = StringUtil.trim(registerDTO.getUsername());
        if (StringUtil.isBlank(userName)) {
            return Result.fail("用户名不能为空");
        }
        if (userService.getByUserName(userName) != null) {
            return Result.fail("用户名已存在");
        }

        String password;
        try {
            password = passwordEncrypt.decrypt(registerDTO.getPassword());
        } catch (RuntimeException e) {
            return Result.fail("密码格式错误");
        }
        if (StringUtil.isBlank(password)) {
            return Result.fail("密码不能为空");
        }

        User user = new User();
        user.setUserName(userName);
        user.setPassword(passwordEncrypt.hash(password));
        String realName = StringUtil.trim(registerDTO.getRealName());
        user.setRealName(StringUtil.isBlank(realName) ? userName : realName);
        user.setEmail(StringUtil.trim(registerDTO.getEmail()));
        user.setPhone(StringUtil.trim(registerDTO.getPhone()));
        user.setSex(SEX_UNKNOWN);
        user.setStatus(STATUS_ENABLED);
        userService.add(user, null);
        return Result.ok();
    }

    @ApiOperation("注销登录")
    @Post
    @Mapping("/logout")
    public Result<Void> logout() {
        long startTimeMS = System.currentTimeMillis();
        LogLogin logLogin = new LogLogin();
        logLogin.setType(LogConstants.LOG_TYPE_LOGOUT);
        try {
            logLogin.setIp(Context.current().realIp());
            logLogin.setDevice(LoginUtil.getLoginUser().getDevice());
            logLogin.setUserAgent(Context.current().userAgent());
            LoginUtil.logout();
            logLogin.setSucceed(true);
        } catch (Throwable e) {
            logLogin.setSucceed(false);
            throw e;
        } finally {
            try {
                logLogin.setCostTime(Math.toIntExact((System.currentTimeMillis() - startTimeMS)));
                LogUtil.addLoginLog(logLogin);
            } catch (Exception e) {
                log.error("记录注销登录日志失败", e);
            }
        }

        return Result.ok();
    }

    @ApiOperation("获取登录信息")
    @Get
    @Mapping("/getLoginInfo")
    public Result<LoginInfoVO> getLoginInfo() {
        LoginInfoVO vo = new LoginInfoVO();
        vo.setLoginUser(LoginUtil.getLoginUser());
        vo.setPermissions(permissionService.listTreeByUserId(LoginUtil.getLoginUserId()));
        return Result.ok(vo);
    }

    @ApiOperation("修改我的密码")
    @Post
    @Mapping("/modifyMyPassword")
    public Result<?> modifyMyPassword(@Validated @Body ModifyMyPasswordDTO modifyMyPasswordDTO) {
        // 获取密码复杂度设置
        int complex = paramService.getInt(ParamConstants.PARAM_SYS_PASSWORD_LEVEL, 3);
        complex = Math.clamp(complex, 0, 4);

        String oldPwd = passwordEncrypt.decrypt(modifyMyPasswordDTO.getOldPassword());
        String newPwd = passwordEncrypt.decrypt(modifyMyPasswordDTO.getNewPassword());

        PasswordCheckResult result = PasswordChecker.builder()
                .complex(complex)
                .build()
                .check(newPwd);
        if (!result.isOk()) { //新密码不符合规范
            return Result.fail(result.getMessage());
        }

        String dbPwd = userService.getByUserId(LoginUtil.getLoginUserId()).getPassword();
        if (!passwordEncrypt.match(oldPwd, dbPwd)) {
            return Result.fail("原密码不正确");
        }

        userService.updatePassword(LoginUtil.getLoginUserId(), newPwd);
        return Result.ok();
    }

    /**
     * 记录登录日志，异常时忽略，不影响登录结果。
     *
     * @param succeed     是否成功
     * @param failReason  失败原因
     * @param ip          登录 ip
     * @param userAgent   UserAgent
     * @param startTime   开始时间戳（毫秒）
     * @param loginUserId 登录用户 id，失败时为 null
     */
    private void recordLoginLog(boolean succeed, String failReason, String ip, String userAgent,
                                long startTime, String loginUserId) {
        try {
            LogLogin logLogin = new LogLogin();
            logLogin.setType(LogConstants.LOG_TYPE_LOGIN);
            logLogin.setSucceed(succeed);
            logLogin.setFailReason(failReason);
            logLogin.setIp(ip);
            logLogin.setUserAgent(userAgent);
            logLogin.setDevice("pc");
            logLogin.setCostTime(Math.toIntExact(System.currentTimeMillis() - startTime));
            logLogin.setCreateBy(loginUserId != null ? loginUserId : LoginUtil.getSystemLoginUserId());
            LogUtil.addLoginLog(logLogin);
        } catch (Throwable ignored) {
            // 写登录日志失败不影响登录返回
        }
    }
}
