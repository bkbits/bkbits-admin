package com.bkbits.admin.config;

import cn.dev33.satoken.listener.SaTokenListenerForSimple;
import cn.dev33.satoken.stp.StpUtil;
import com.bkbits.admin.sys.service.AuthService;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;

@Component
public class SaTokenListenerImpl extends SaTokenListenerForSimple {
    @Inject
    private AuthService authService;

    @Override
    public void doLogout(String loginType, Object loginId, String tokenValue) {
        doLogout(loginId);
    }

    @Override
    public void doKickout(String loginType, Object loginId, String tokenValue) {
        doLogout(loginId);
    }

    private void doLogout(Object loginId) {
        if (!StpUtil.isLogin(loginId)) {
            authService.removeUserCache(String.valueOf(loginId));
        }
    }
}
