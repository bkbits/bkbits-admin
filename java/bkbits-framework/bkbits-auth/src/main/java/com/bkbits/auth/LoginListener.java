package com.bkbits.auth;

import cn.dev33.satoken.listener.SaTokenListenerForSimple;
import cn.dev33.satoken.stp.StpUtil;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Init;

@Component
public class LoginListener extends SaTokenListenerForSimple {
    @Init
    public void init() {
        LoginCounter.init(
                StpUtil.searchSessionId(
                                "",
                                0,
                                -1,
                                false)
                        .size()
        );
    }

    @Override
    public void doCreateSession(String id) {
        LoginCounter.doLogin();
    }

    @Override
    public void doLogoutSession(String id) {
        LoginCounter.doLogout();
    }
}
