package com.bkbits.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bkbits.admin.mapper.UserMapper;
import com.bkbits.admin.pojo.*;
import com.bkbits.admin.service.RoleService;
import com.bkbits.admin.service.UserService;
import com.bkbits.auth.LoginUtil;
import com.bkbits.auth.OnlineUser;
import com.bkbits.core.PageQuery;
import com.bkbits.core.PageResult;
import com.bkbits.core.Result;
import com.bkbits.dbo.entity.Role;
import com.bkbits.dbo.entity.User;
import com.bkbits.encrypt.IPasswordEncrypt;
import com.bkbits.logging.annotations.Log;
import com.bkbits.orm.PageUtil;
import com.bkbits.util.StringUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.noear.solon.annotation.*;
import org.noear.solon.validation.annotation.NotBlank;
import org.noear.solon.validation.annotation.Valid;
import org.noear.solon.validation.annotation.Validated;

import java.util.List;

/**
 * 用户控制器。
 */
@Api("用户接口")
@Controller
@Mapping("/api/sys/user")
@Valid
public class UserController {
    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private UserService userService;

    @Inject
    private RoleService roleService;

    @Inject
    private IPasswordEncrypt passwordEncrypt;


    /**
     * 分页查询在线用户。
     *
     * @return 分页结果
     */
    @ApiOperation("查询在线用户")
    @Get
    @Mapping("/online")
    @SaCheckPermission("admin.user.online")
    public PageResult<OnlineUser> queryOnlineUser() {
        return LoginUtil.pageOnlineUser(PageQuery.current());
    }

    @ApiOperation("强制用户下线")
    @Post
    @Mapping("/kickout")
    @SaCheckPermission("admin.user.kickout")
    public Result<?> kickout(@Validated @Body KickoutUserDTO dto) {
        String userId = StringUtil.trim(dto.getUserId());
        String onlineId = StringUtil.trim(dto.getOnlineId());
        if (onlineId == null) { // 强制用户所有登录设备下线
            LoginUtil.kickoutByUserId(userId);
        } else { // 强制某一个登录下线
            LoginUtil.kickoutByOnlineId(userId, onlineId);
        }
        return Result.ok();
    }

    /**
     * 分页查询用户。
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    @ApiOperation("分页查询用户")
    @Get
    @Mapping("/query")
    @SaCheckPermission("admin.user.query")
    public PageResult<UserVO> query(@Validated UserQueryDTO dto) {
        return easyEntityQuery.queryable(User.class)
                .whereObject(dto)
                .selectAutoInclude(UserVO.class)
                .toPageResult(PageUtil.current());
    }

    /**
     * 按编号查询用户。
     *
     * @param userId 用户编号
     * @return 用户；不存在时返回 null
     */
    @ApiOperation("按编号查询用户")
    @Get
    @Mapping("/getByUserId")
    @SaCheckPermission("admin.user.query")
    public Result<UserVO> getByUserId(@ApiParam("用户编号") @Param("userId") @NotBlank String userId) {
        return Result.ok(
                easyEntityQuery.queryable(User.class)
                        .whereById(userId)
                        .selectAutoInclude(UserVO.class)
                        .singleNotNull("找不到用户")
        );
    }

    /**
     * 按用户名查询用户。
     *
     * @param userName 用户名
     * @return 用户；不存在时返回 null
     */
    @ApiOperation("按用户名查询用户")
    @Get
    @Mapping("/getByUserName")
    @SaCheckPermission("admin.user.query")
    public Result<UserVO> getByUserName(@ApiParam("用户名") @Param("userName") @NotBlank String userName) {
        return Result.ok(
                easyEntityQuery.queryable(User.class)
                        .where(u -> u.userName().eq(userName))
                        .selectAutoInclude(UserVO.class)
                        .singleNotNull("找不到用户")
        );
    }

    /**
     * 新增用户。
     *
     * @param dto 用户输入参数
     * @return 新增后的用户
     */
    @ApiOperation("新增用户")
    @Post
    @Mapping("/add")
    @SaCheckPermission("admin.user.add")
    @Log(value = "新增用户", module = "用户管理", type = Log.INSERT)
    public Result<Void> add(@Validated @Body UserAddUpdateDTO dto) {
        if (StringUtil.isBlank(dto.getPassword())) {
            return Result.fail("密码不能为空");
        }
        User user = UserMapper.INSTANCE.toAddEntity(dto);
        String password = passwordEncrypt.decrypt(user.getPassword());
        password = passwordEncrypt.hash(password);
        user.setPassword(password);
        userService.add(user, dto.getDeptId());
        return Result.ok();
    }

    /**
     * 更新用户。
     *
     * @param dto 用户输入参数
     * @return 操作结果
     */
    @ApiOperation("更新用户")
    @Post
    @Mapping("/update")
    @SaCheckPermission("admin.user.update")
    @Log(value = "编辑用户", module = "用户管理", type = Log.UPDATE)
    public Result<Void> update(@Validated @Body UserUpdateDTO dto) {
        userService.update(UserMapper.INSTANCE.toUpdateEntity(dto));
        return Result.ok();
    }

    /**
     * 更新当前登录用户密码。
     *
     * @param dto 密码更新参数
     * @return 操作结果
     */
    @ApiOperation("重置密码")
    @SaCheckPermission("admin.user.resetPassword")
    @Post
    @Mapping("/resetPassword")
    @Log(value = "重置密码", module = "用户管理", type = Log.UPDATE)
    public Result<Void> resetPassword(@Validated @Body UserResetPasswordDTO dto) {
        String userId = LoginUtil.getLoginUserId();
        if (StringUtil.equals(dto.getUserId(), userId)) {
            return Result.fail("不能重置自身账号密码");
        }

        String pwd = passwordEncrypt.decrypt(dto.getPassword());
        userService.updatePassword(dto.getUserId(), pwd);
        return Result.ok();
    }

    /**
     * 按编号删除用户及其角色关联。
     *
     * @param dto 编号参数
     * @return 操作结果
     */
    @ApiOperation("删除用户")
    @Post
    @Mapping("/remove")
    @SaCheckPermission("admin.user.remove")
    @Log(value = "删除用户", module = "用户管理", type = Log.DELETE)
    public Result<Void> remove(@Validated @Body IdDTO dto) {
        if (LoginUtil.getLoginUserId().equals(dto.getId())) {
            return Result.fail("不能删除自己");
        }
        userService.removeById(dto.getId());
        LoginUtil.kickoutByUserId(dto.getId());

        return Result.ok();
    }

    /**
     * 使用给定角色集合替换用户现有的全部角色绑定。
     *
     * @param dto 用户绑定角色参数
     * @return 操作结果
     */
    @ApiOperation("绑定角色到用户")
    @Post
    @Mapping("/bindRole")
    @SaCheckPermission("admin.user.bind")
    @Log(value = "分配角色", module = "用户管理", type = Log.UPDATE)
    public Result<Void> bindRolesToUser(@Validated @Body BindRolesToUserDTO dto) {
        roleService.bingUserRole(dto.getUserId(), dto.getRoleIds());
        return Result.ok();
    }

    /**
     * 查询用户所有角色
     *
     * @param userId 用户id
     * @return 操作结果
     */
    @ApiOperation("查询用户所有角色")
    @Get
    @Mapping("/getRolesByUserId")
    @SaCheckPermission("admin.user.bind")
    public Result<List<Role>> listRoles(@ApiParam("用户id") @Param("userId") String userId) {
        return Result.ok(roleService.getRolesByUserId(userId, false));
    }
}
