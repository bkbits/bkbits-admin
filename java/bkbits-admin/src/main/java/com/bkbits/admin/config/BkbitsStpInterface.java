package com.bkbits.admin.config;

import cn.dev33.satoken.stp.StpInterface;
import com.bkbits.admin.service.AuthService;
import com.bkbits.dbo.constants.BaseConstants;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;

import java.util.List;

/**
 * 权限数据源实现。
 *
 * <p>按用户 -> 角色 -> 权限的关联关系加载权限码与角色码，供 sa-token 注解鉴权使用。
 * 查询不到关联数据时返回空集合（系统用户 {@code "0"} 即属此类）。</p>
 */
@Component
public class BkbitsStpInterface implements StpInterface, BaseConstants {
    @Inject
    private AuthService authService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return authService.getPermissionNamesByUserId(String.valueOf(loginId));
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return authService.getRoleCodesByUserId(String.valueOf(loginId));
    }
}
