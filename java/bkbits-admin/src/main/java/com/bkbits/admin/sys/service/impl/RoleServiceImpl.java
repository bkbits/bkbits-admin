package com.bkbits.admin.sys.service.impl;

import com.bkbits.admin.constants.AuthConstants;
import com.bkbits.admin.permission.IDataScope;
import com.bkbits.admin.sys.service.AuthService;
import com.bkbits.admin.sys.service.RoleService;
import com.bkbits.auth.LoginUtil;
import com.bkbits.core.exception.ServiceException;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.*;
import com.bkbits.util.CollectionUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.CacheRemove;
import org.noear.solon.data.annotation.Transaction;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleServiceImpl implements RoleService, AuthConstants {
    private final Set<String> dataScopeSet;

    @Inject
    private EasyEntityQuery easyEntityQuery;
    @Inject
    private AuthService authService;

    @Inject
    private RoleServiceImpl selfAOP;

    public RoleServiceImpl(@Inject List<IDataScope> dataScopeSet) {
        this.dataScopeSet = dataScopeSet.stream().map(IDataScope::name).collect(Collectors.toSet());
    }

    @Override
    public List<Role> getRolesByUserId(String userId, boolean onlyEnabled) {
        return easyEntityQuery.queryable(Role.class)
                .where(r -> {
                    r.userList().any(
                            u -> u.userId().eq(userId)
                    );
                    r.status().eq(onlyEnabled, BaseConstants.STATUS_ENABLED);
                })
                .toList();
    }

    @Override
    public List<Role> getRolesByUserName(String userName, boolean onlyEnabled) {
        String userId = easyEntityQuery.queryable(User.class)
                .where(u -> u.userName().eq(userName))
                .selectColumn(u -> u.userId())
                .singleOrNull();
        if (userId == null) {
            return Collections.emptyList();
        }
        return selfAOP.getRolesByUserId(userId, onlyEnabled);
    }

    @Override
    public Role getById(String id) {
        return easyEntityQuery.queryable(Role.class)
                .whereById(id)
                .singleNotNull("找不到角色: " + id);
    }

    @Override
    public void addRole(Role role) {
        easyEntityQuery.insertable(role).executeRows();
    }

    @Override
    public void updateRole(Role role) {
        easyEntityQuery.updatable(role).executeRows(1, "更新角色失败");

        // 将所有相关角色的用户踢下线
        easyEntityQuery.queryable(UserRoleRel.class)
                .where(u -> u.roleId().eq(role.getId()))
                .selectColumn(u -> u.userId())
                .toList()
                .forEach(LoginUtil::kickoutByUserId);
    }

    @Transaction
    @Override
    public void removeRoleByIds(List<String> roleIds) {
        List<String> userIds = easyEntityQuery.queryable(UserRoleRel.class)
                .where(u -> u.roleId().in(roleIds))
                .selectColumn(u -> u.userId())
                .toList();
        //删除所有关联数据
        easyEntityQuery.deletable(RoleDataScope.class)
                .allowDeleteStatement(true)
                .where(r -> r.roleId().in(roleIds))
                .executeRows();

        easyEntityQuery.deletable(UserRoleRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.roleId().in(roleIds))
                .executeRows();

        easyEntityQuery.deletable(RolePermissionRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.roleId().in(roleIds))
                .executeRows();

        easyEntityQuery.deletable(RolePermissionDataScopeRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.roleId().in(roleIds))
                .executeRows();

        // 删除本体数据
        easyEntityQuery.deletable(Role.class)
                .allowDeleteStatement(true)
                .where(r -> r.id().in(roleIds))
                .executeRows(roleIds.size(), "部分角色删除失败，请刷新后重试。");

        // 删除所有相关缓存
        roleIds.forEach(authService::removeRoleCache);
        // 将所有相关角色的用户踢下线
        userIds.forEach(LoginUtil::kickoutByUserId);
    }

    @Override
    public void removeRoleById(String roleId) {
        selfAOP.removeRoleByIds(Collections.singletonList(roleId));
    }

    @CacheRemove(keys = CACHE_PREFIX_AUTH + "user:role:#{userId}")
    @Transaction
    @Override
    public void bingUserRole(String userId, List<String> roleIds) {
        easyEntityQuery.deletable(UserRoleRel.class)
                .allowDeleteStatement(true)
                .where(u -> u.userId().eq(userId))
                .executeRows();

        easyEntityQuery.insertable(
                        roleIds.stream()
                                .map(roleId -> {
                                    UserRoleRel rel = new UserRoleRel();
                                    rel.setRoleId(roleId);
                                    rel.setUserId(userId);
                                    return rel;
                                })
                                .collect(Collectors.toList())
                )
                .executeRows();
    }

    @CacheRemove(keys = CACHE_PREFIX_AUTH + "role:permission:#{roleId}")
    @Transaction
    @Override
    public void bindRolePermissions(String roleId, List<String> permissionIds) {
        easyEntityQuery.deletable(RolePermissionRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.roleId().eq(roleId))
                .executeRows();

        easyEntityQuery.insertable(
                        permissionIds.stream()
                                .map(permitId -> {
                                    RolePermissionRel rel = new RolePermissionRel();
                                    rel.setRoleId(roleId);
                                    rel.setPermissionId(permitId);
                                    return rel;
                                })
                                .collect(Collectors.toList())
                )
                .executeRows();
        authService.removeRoleCache(roleId);
    }

    @CacheRemove(keys = CACHE_PREFIX_AUTH + "role:pds:#{roleId}:#{permissionId}")
    @Transaction
    @Override
    public void bingRolePermissionDataScopes(String roleId, String permissionId, List<String> dataScopes) {
        List<String> permissionDataScopes = easyEntityQuery.queryable(PermissionDataScope.class)
                .where(p -> p.permissionId().eq(
                        ValidUtil.requireString(permissionId, "权限编号不能为空")
                ))
                .selectColumn(p -> p.dataScope())
                .toList();

        // 校验所有权限是否都在权限数据域列表内
        for (String dataScope : dataScopes) {
            ValidUtil.requireTrue(permissionDataScopes.contains(dataScope), "不合法的数据域: " + dataScope);
        }

        // 删除原角色针对某个权限绑定的所有数据域
        easyEntityQuery.deletable(RolePermissionDataScopeRel.class)
                .allowDeleteStatement(true)
                .where(r -> {
                    r.roleId().eq(roleId);
                    r.permissionId().eq(permissionId);
                })
                .executeRows();

        if (CollectionUtil.isEmpty(dataScopes)) {
            authService.removeRoleCache(roleId);
            return;
        }

        // 插入新的数据域
        easyEntityQuery.insertable(
                        dataScopes.stream()
                                .map(dataScope -> {
                                    RolePermissionDataScopeRel rel = new RolePermissionDataScopeRel();
                                    rel.setRoleId(roleId);
                                    rel.setPermissionId(permissionId);
                                    rel.setDataScope(dataScope);
                                    return rel;
                                })
                                .collect(Collectors.toList())
                )
                .executeRows();
        authService.removeRoleCache(roleId);
    }

    @Override
    public List<String> listRoleDataScopes(String roleId, String permissionId) {
        return easyEntityQuery.queryable(RolePermissionDataScopeRel.class)
                .where(r -> {
                    r.roleId().eq(roleId);
                    r.permissionId().eq(permissionId);
                })
                .selectColumn(r -> r.dataScope())
                .toList();
    }

    @CacheRemove(
            keys = CACHE_PREFIX_AUTH + "role:ds:#{roleId}"
    )
    @Transaction
    @Override
    public void bindRoleDataScopes(String roleId, List<String> dataScopeList) {

        for (String dataScope : dataScopeList) {
            if (!dataScopeSet.contains(dataScope)) {
                throw new ServiceException("非法的数据域: " + dataScope);
            }
        }

        easyEntityQuery.deletable(RoleDataScope.class)
                .allowDeleteStatement(true)
                .where(r -> r.roleId().eq(roleId))
                .executeRows();

        if (CollectionUtil.isNotEmpty(dataScopeList)) {
            easyEntityQuery.insertable(
                            dataScopeList.stream()
                                    .map(dataScopeName -> {
                                        RoleDataScope dataScope = new RoleDataScope();
                                        dataScope.setRoleId(roleId);
                                        dataScope.setDataScope(dataScopeName);
                                        return dataScope;
                                    })
                                    .collect(Collectors.toList())
                    )
                    .executeRows();
        }
        authService.removeRoleCache(roleId);
    }
}
