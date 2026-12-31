package com.bkbits.admin.sys.service.impl;

import com.bkbits.admin.constants.AuthConstants;
import com.bkbits.admin.sys.service.AuthService;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.Permission;
import com.bkbits.dbo.entity.Role;
import com.bkbits.dbo.entity.RoleDataScope;
import com.bkbits.dbo.entity.RolePermissionDataScopeRel;
import com.bkbits.util.CollectionUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import lombok.NonNull;
import org.noear.snack4.codec.TypeRef;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.Cache;
import org.noear.solon.data.cache.CacheTagsService;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AuthServiceImpl implements AuthService, BaseConstants, AuthConstants {
    private static final Type LIST_STR_TYPE = new TypeRef<List<String>>() {
    }.getType();

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private CacheTagsService cacheService;

    @Inject
    private AuthServiceImpl aopSelf;

    @Override
    public void removeUserCache(String userId) {
        cacheService.remove(CACHE_PREFIX_AUTH + "userRole:" + userId);
    }

    @Override
    public void clearRoleCache() {
        cacheService.removeTag(CACHE_TAG_AUTH_ROLE_CACHED);
    }

    @Override
    public void removeRoleCache(String roleId) {
        cacheService.removeTag("Role-" + roleId);
    }

    @Override
    public List<String> getRoleCodesByUserId(@NonNull String userId) {
        return aopSelf.getRolesByUserId(userId)
                .stream()
                .map(Role::getCode)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getRoleIdsByUserId(@NonNull String userId) {
        return aopSelf.getRolesByUserId(userId)
                .stream()
                .map(Role::getId)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getUserPermissionDataScopes(@NonNull String userId, @NonNull String permission) {
        List<String> dataScopes = new ArrayList<>();

        List<String> roleIds = getRoleIdsByUserId(userId);
        for (String roleId : roleIds) {
            // 获取角色的数据域
            List<String> dsList = cacheService.get(CACHE_PREFIX_AUTH + "roleDS:" + roleId, LIST_STR_TYPE);
            if (CollectionUtil.isNotEmpty(dsList)) {
                dataScopes.addAll(dsList);
            }

            // 获取角色权限数据域
            dsList = getUserPermissionDataScopes(roleId, permission);
            if (CollectionUtil.isNotEmpty(dsList)) {
                dataScopes.addAll(dsList);
            }
        }

        // 对数据域进行去重
        return dataScopes.stream()
                .distinct()
                .collect(Collectors.toList());
    }

    @Cache(key = CACHE_PREFIX_AUTH + "userRole:#{userId}")
    public List<Role> getRolesByUserId(String userId) {
        return easyEntityQuery.queryable(Role.class)
                .where(r -> {
                    r.status().eq(STATUS_ENABLED);
                    r.userList().any(u -> u.userId().eq(userId));
                })
                .select(r -> r.FETCHER.id().code())
                .toList();
    }

    @Cache(key = CACHE_PREFIX_AUTH + "roleDS:#{roleId}", tags = CACHE_TAG_AUTH_ROLE_CACHED + ",Role-#{roleId}")
    public List<String> getRoleDataScopes(@NonNull String roleId) {
        return easyEntityQuery.queryable(RoleDataScope.class)
                .where(r -> r.roleId().eq(roleId))
                .select(r -> r.dataScope())
                .toList();
    }

    @Cache(key = CACHE_PREFIX_AUTH + "rolePermissionDS:#{roleId}:#{permission}",
            tags = CACHE_TAG_AUTH_ROLE_CACHED + ",Role-#{roleId}")
    public List<String> getRoleDataScopes(@NonNull String roleId, @NonNull String permission) {
        return easyEntityQuery.queryable(RolePermissionDataScopeRel.class)
                .where(r -> {
                    r.roleId().eq(roleId);
                    r.permissionId().eq(
                            r.expression().subQueryable(Permission.class)
                                    .where(p -> p.permission().eq(permission))
                                    .selectColumn(p -> p.id())
                    );
                })
                .select(r -> r.dataScope())
                .toList();
    }

    @Cache(key = CACHE_PREFIX_AUTH + "rolePermission:#{roleId}", tags = CACHE_TAG_AUTH_ROLE_CACHED + ",Role-#{roleId}")
    @Override
    public List<String> getPermissionsByRoleId(@NonNull String roleId) {
        return easyEntityQuery.queryable(Permission.class)
                .where(p -> {
                    p.status().eq(STATUS_ENABLED);
                    p.roleList().any(r -> r.id().eq(roleId));
                    p.permission().isNotNull();
                })
                .selectColumn(p -> p.permission())
                .toList();
    }

    @Override
    public List<String> getPermissionsByUserId(@NonNull String userId) {
        List<String> roleIds = getRoleIdsByUserId(userId);
        return roleIds.stream()
                .map(aopSelf::getPermissionsByRoleId)
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }
}
