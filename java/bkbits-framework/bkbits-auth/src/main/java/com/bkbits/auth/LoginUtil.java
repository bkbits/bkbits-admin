package com.bkbits.auth;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.SaTokenException;
import cn.dev33.satoken.fun.SaFunction;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.session.SaTerminalInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import com.bkbits.core.PageQuery;
import com.bkbits.core.PageResult;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.noear.solon.Solon;
import org.noear.solon.data.cache.CacheService;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 登录工具类，基于 sa-token {@link StpUtil} 封装登录、会话与权限校验操作。
 *
 * <p>
 * 登录用户的详细信息（{@link LoginUser}）保存于 token 会话中，
 * 可通过 {@link #getLoginUser()} 等方法获取。
 * </p>
 */
@Slf4j
@UtilityClass
public class LoginUtil {
    /**
     * 登录用户在会话中的属性键
     */
    private static final String LOGIN_USER_KEY = "LoginUser";
    private static final String TERMINAL_ONLINE_ID = "OnlineId";
    private static final CacheService cacheService = Solon.context().getBean(CacheService.class);
    private static final String CACHE_ONLINE_TOTAL = "cache:online:total";
    private static final int CACHE_ONLINE_TOTAL_TTL = 30;

    public String getSystemLoginUserId() {
        return "0";
    }

    /**
     * 当前会话登录指定用户，并将用户信息存入会话。
     *
     * @param loginUser 登录用户信息
     */
    public LoginUser login(@NotNull LoginUser loginUser) {
        try {
            if (StpUtil.isLogin()) {
                StpUtil.logout();
            }
        } catch (Throwable ex) {
            log.warn("登陆前的注销登录失败", ex);
        }

        SaLoginParameter loginParameter = SaLoginParameter.create();
        loginParameter.setDeviceType(loginUser.getDevice());
        loginParameter.setTerminalExtra(TERMINAL_ONLINE_ID,
                UUID.randomUUID().toString().replaceAll("-", "")
        );

        StpUtil.login(loginUser.getUserId(), loginParameter);
        LoginUser stored = LoginUser.builder()
                .userId(loginUser.getUserId())
                .userName(loginUser.getUserName())
                .loginTime(loginUser.getLoginTime())
                .ip(loginUser.getIp())
                .device(loginUser.getDevice())
                .deptId(loginUser.getDeptId())
                .build();
        StpUtil.getTokenSession().set(LOGIN_USER_KEY, stored);


        return stored;
    }

    /**
     * 当前会话注销登录。
     */
    public void logout() {
        checkLogin();
        StpUtil.logout();
    }

    /**
     * 按 userId 将对应会话踢下线。
     *
     * @param userId 用户id
     */
    public void kickoutByUserId(@NotNull String userId) {
        StpUtil.kickout(userId);
        removeOnlineTotalCache();
    }

    /**
     * 按 userId + device 将对应会话踢下线。
     *
     * @param userId 用户id
     * @param device 登录设备
     */
    public void kickoutByUserId(@NotNull String userId, String device) {
        StpUtil.kickout(userId, device);
        removeOnlineTotalCache();
    }

    /**
     * 按 token 将对应会话踢下线。
     *
     * @param token 会话 token
     */
    public void kickout(@NotNull String token) {
        StpUtil.kickoutByTokenValue(token);
        removeOnlineTotalCache();
    }

    /**
     * 按sessionId 将对应会话踢下线
     *
     * @param onlineId 会话id
     */
    public void kickoutByOnlineId(@NotNull String userId, @NotNull String onlineId) {
        List<SaTerminalInfo> terminalInfos = StpUtil.getTerminalListByLoginId(userId);
        if (terminalInfos == null || terminalInfos.isEmpty()) {
            return;
        }

        for (SaTerminalInfo terminalInfo : terminalInfos) {
            String terminalOnlineId = String.valueOf(terminalInfo.getExtra(TERMINAL_ONLINE_ID));
            if (onlineId.equals(terminalOnlineId)) {
                kickout(terminalInfo.getTokenValue());
                break;
            }
        }
    }

    /**
     * 获取当前登录用户 ID，未登录抛出 {@link NotLoginException}。
     *
     * @return 登录用户 ID
     * @throws SaTokenException 会话中不存在登录用户信息时抛出
     */
    public @NotNull String getLoginUserId() {
        checkLogin();
        return StpUtil.getLoginIdAsString();
    }

    /**
     * 获取当前登录用户，未登录抛出 {@link NotLoginException}。
     *
     * @return 登录用户信息
     * @throws SaTokenException 会话中不存在登录用户信息时抛出
     */
    public @NotNull LoginUser getLoginUser() {
        checkLogin();
        LoginUser loginUser = (LoginUser) StpUtil.getStpLogic()
                .getTokenSession(false)
                .get(LOGIN_USER_KEY);
        if (loginUser == null) {
            throw new SaTokenException("会话中不存在登录用户信息");
        }
        return loginUser;
    }

    /**
     * 更新当前登录用户信息（写入当前 token 会话）。
     *
     * @param loginUser 新的登录用户信息
     */
    public void updateLoginUser(LoginUser loginUser) {
        checkLogin();
        StpUtil.getStpLogic().getTokenSession(false).set(LOGIN_USER_KEY, loginUser);
    }

    /**
     * 按 token 获取登录用户，token 无效或会话中无用户信息时返回 {@code null}。
     *
     * @param token 会话 token
     * @return 登录用户信息或 null
     */
    public @Nullable LoginUser getLoginUserByToken(@NotNull String token) {
        token = token.trim();
        if (token.isEmpty()) {
            return null;
        }
        SaSession session = StpUtil.getStpLogic().getTokenSessionByToken(token, false);
        if (session == null) {
            return null;
        }
        Object loginUser = session.get(LOGIN_USER_KEY);
        return loginUser instanceof LoginUser ? (LoginUser) loginUser : null;
    }

    /**
     * 按用户 id 获取登录用户列表（同一账号多端登录时可能返回多条）。
     *
     * @param userId 用户 id
     * @param device 登录设备，为空时不限设备
     * @return 登录用户列表；账号未登录或会话中无用户信息时返回 {@code null}
     */
    public @Nullable List<LoginUser> getLoginUserByUserId(@NotNull Object userId, @Nullable String device) {
        List<SaTerminalInfo> infos = StpUtil.getTerminalListByLoginId(userId, device);
        return infos.stream()
                .map(info -> {
                    SaSession session = StpUtil.getStpLogic().getTokenSessionByToken(info.getTokenValue(), false);
                    if (session == null) {
                        return null;
                    }

                    Object loginUser = session.get(LOGIN_USER_KEY);
                    if (!(loginUser instanceof LoginUser)) {
                        return null;
                    }
                    return (LoginUser) loginUser;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 判断当前会话是否已登录。
     *
     * @return 已登录返回 true
     */
    public boolean isLogin() {
        try {
            return StpUtil.isLogin();
        } catch (SaTokenException e) {
            // 非 Web 请求上下文（如应用启动期）视为未登录
            return false;
        }
    }

    /**
     * 校验当前会话是否已登录，未登录抛出 {@link NotLoginException}。
     */
    public void checkLogin() {
        StpUtil.checkLogin();
    }

    /**
     * 临时切换当前会话登录身份，执行完 {@code function} 后自动切回原身份。
     *
     * @param userId   临时切换的账号 id
     * @param function 切换期间执行的操作
     */
    public void switchTo(Object userId, SaFunction function) {
        StpUtil.switchTo(userId, function);
    }

    /**
     * 临时切换当前会话登录身份，需在操作完成后调用 {@link #endSwitch()} 切回。
     *
     * @param userId 临时切换的账号 id
     */
    public void switchTo(Object userId) {
        StpUtil.switchTo(userId);
    }

    /**
     * 结束身份切换，恢复为原登录身份。
     */
    public void endSwitch() {
        StpUtil.endSwitch();
    }

    // 清楚在线用户数量缓存
    private void removeOnlineTotalCache() {
        cacheService.remove(CACHE_ONLINE_TOTAL);
    }

    // 获取在线用户数量
    private int getOnlineTotal() {
        Integer total = cacheService.get(CACHE_ONLINE_TOTAL, Integer.class);
        if (total == null) {
            total = StpUtil.searchSessionId(
                            "",
                            0,
                            -1,
                            false)
                    .size();
            cacheService.store(CACHE_ONLINE_TOTAL, total, CACHE_ONLINE_TOTAL_TTL);
        }
        return total;
    }

    // 获取在线信息
    private @Nullable OnlineUser getOnlineUser(@NotNull String sessionId) {
        SaSession session = StpUtil.getSessionBySessionId(sessionId);
        if (session == null) {
            return null;
        }
        List<SaTerminalInfo> terminalInfos = StpUtil.getTerminalListByLoginId(session.getLoginId());
        List<OnlineTerminal> terminalList = new ArrayList<>();
        String userId = String.valueOf(session.getLoginId());
        String userName = null;
        for (SaTerminalInfo terminalInfo : terminalInfos) {
            LoginUser loginUser = getLoginUserByToken(terminalInfo.getTokenValue());
            if (loginUser == null) {
                continue;
            }
            userName = loginUser.getUserName();

            String onlineId = String.valueOf(terminalInfo.getExtra(TERMINAL_ONLINE_ID));
            terminalList.add(
                    OnlineTerminal.builder()
                            .onlineId(onlineId)
                            .token(maskSensitive(terminalInfo.getTokenValue()))
                            .loginTime(loginUser.getLoginTime())
                            .ip(loginUser.getIp())
                            .device(loginUser.getDevice())
                            .deptId(loginUser.getDeptId())
                            .build()
            );
        }
        if (terminalList.isEmpty() || userName == null) {
            return null;
        }

        terminalList.sort(Comparator.comparing(OnlineTerminal::getLoginTime).reversed());

        return OnlineUser.builder()
                .userId(userId)
                .userName(userName)
                .terminalList(Collections.unmodifiableList(terminalList))
                .build();
    }

    /**
     * 分页查询在线登录用户。
     *
     * @param pageQuery 分页参数
     * @return 分页结果
     */
    public PageResult<OnlineUser> pageOnlineUser(@NotNull PageQuery pageQuery) {
        int total = getOnlineTotal();
        int size = Math.toIntExact(pageQuery.getPageSize());
        int start = Math.toIntExact((pageQuery.getPage() - 1) * size);
        if (start >= total) {
            return PageResult.page(total, Collections.emptyList());
        }

        if (start + size > total) {
            size = total - start;
        }

        List<String> sessionIdList = StpUtil.searchSessionId(
                "",
                start,
                size << 1,
                false
        );

        List<OnlineUser> onlineUserList = sessionIdList.stream()
                .map(LoginUtil::getOnlineUser)
                .filter(Predicate.not(Objects::isNull))
                .limit(size)
                .collect(Collectors.toList());

        return PageResult.page(total, onlineUserList);
    }

    /**
     * 判断当前登录用户是否同时拥有全部指定权限。
     *
     * @param permissions 权限标识数组
     * @return 全部拥有返回 true
     */
    public boolean hasPermission(String... permissions) {
        return StpUtil.hasPermissionAnd(permissions);
    }

    /**
     * 判断当前登录用户是否拥有任一指定权限。
     *
     * @param permissions 权限标识数组
     * @return 拥有任一返回 true
     */
    public boolean hasPermissionOr(String... permissions) {
        return StpUtil.hasPermissionOr(permissions);
    }

    /**
     * 校验当前登录用户是否同时拥有全部指定权限，不满足抛出异常。
     *
     * @param permissions 权限标识数组
     */
    public void checkPermission(String... permissions) {
        StpUtil.checkPermissionAnd(permissions);
    }

    /**
     * 校验当前登录用户是否拥有任一指定权限，不满足抛出异常。
     *
     * @param permissions 权限标识数组
     */
    public void checkPermissionOr(String... permissions) {
        StpUtil.checkPermissionOr(permissions);
    }

    /**
     * 判断当前登录用户是否同时拥有全部指定角色。
     *
     * @param roles 角色标识数组
     * @return 全部拥有返回 true
     */
    public boolean hasRole(String... roles) {
        return StpUtil.hasRoleAnd(roles);
    }

    /**
     * 判断当前登录用户是否拥有任一指定角色。
     *
     * @param roles 角色标识数组
     * @return 拥有任一返回 true
     */
    public boolean hasRoleOr(String... roles) {
        return StpUtil.hasRoleOr(roles);
    }

    /**
     * 校验当前登录用户是否同时拥有全部指定角色，不满足抛出异常。
     *
     * @param roles 角色标识数组
     */
    public void checkRole(String... roles) {
        StpUtil.checkRoleAnd(roles);
    }

    /**
     * 校验当前登录用户是否拥有任一指定角色，不满足抛出异常。
     *
     * @param roles 角色标识数组
     */
    public void checkRoleOr(String... roles) {
        StpUtil.checkRoleOr(roles);
    }

    private String maskSensitive(String str) {
        if (str == null) {
            return null;
        }
        return str.substring(0, 4) + "****" + str.substring(str.length() - 4);
    }
}
