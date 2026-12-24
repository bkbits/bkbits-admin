package com.bkbits.admin.config;

import cn.dev33.satoken.stp.StpInterface;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.Permission;
import com.bkbits.dbo.entity.Role;
import com.bkbits.util.CollectionUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.Cache;
import org.noear.solon.data.annotation.CacheRemove;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限数据源实现。
 *
 * <p>按用户 -> 角色 -> 权限的关联关系加载权限码与角色码，供 sa-token 注解鉴权使用。
 * 查询不到关联数据时返回空集合（系统用户 {@code "0"} 即属此类）。</p>
 */
@Component
public class BkbitsStpInterface implements StpInterface, BaseConstants {

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private BkbitsStpInterface aop;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<String> roleCodes = aop.listRoleCodesCached(String.valueOf(loginId));
        if (CollectionUtil.isEmpty(roleCodes)) {
            return List.of();
        }

        return roleCodes.stream()
                .map(aop::listPermissionNameByRoleCodeCached) //逐个角色获取权限名称列表
                .flatMap(List::stream) //全部平铺展开
                .distinct() // 去重
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return aop.listRoleCodesCached(String.valueOf(loginId));
    }

    /**
     * 查询角色权限集合
     *
     * @param roleCode 角色代码
     * @return 角色权限集合
     */
    @Cache(key = "cache:auth:rolePermissions:#{roleCode}", tags = CACHE_TAG_AUTH)
    private List<String> listPermissionNameByRoleCodeCached(String roleCode) {
        return easyEntityQuery.queryable(Permission.class)
                .where(p -> {
                    p.status().eq(BaseConstants.STATUS_ENABLED);
                    p.roleList().any(r -> r.code().eq(roleCode));
                })
                .selectColumn(p -> p.name())
                .toList();
    }

    /**
     * 查询用户绑定的角色 code 集合。
     *
     * @param userId 用户 id
     * @return 角色 code 集合
     */
    @Cache(key = "cache:auth:userRoles:#{userId}", tags = CACHE_TAG_AUTH)
    private List<String> listRoleCodesCached(String userId) {
        return easyEntityQuery.queryable(Role.class)
                .where(r -> r.userList().any(u -> u.userId().eq(userId)))
                .selectColumn(r -> r.code())
                .toList();
    }

    /**
     * 删除对应用户的角色缓存
     *
     * @param userId 用户id
     */
    @CacheRemove(keys = "cache:auth:userRoles:#{userId}")
    public void clearUserCache(String userId) {
    }

    /**
     * 清空权限缓存
     */
    @CacheRemove(tags = CACHE_TAG_AUTH)
    public void clearAuthCache() {
    }
}
