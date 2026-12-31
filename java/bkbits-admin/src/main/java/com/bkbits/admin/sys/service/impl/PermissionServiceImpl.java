package com.bkbits.admin.sys.service.impl;

import com.bkbits.admin.constants.AuthConstants;
import com.bkbits.admin.permission.IDataScope;
import com.bkbits.admin.sys.pojo.DataScopeVO;
import com.bkbits.admin.sys.service.AuthService;
import com.bkbits.admin.sys.service.PermissionService;
import com.bkbits.core.exception.ServiceException;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.Permission;
import com.bkbits.dbo.entity.PermissionDataScope;
import com.bkbits.dbo.entity.RolePermissionDataScopeRel;
import com.bkbits.dbo.entity.RolePermissionRel;
import com.bkbits.util.CollectionUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.Transaction;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class PermissionServiceImpl implements PermissionService, BaseConstants, AuthConstants {
    private final Map<String, String> dataScopeNameMap;
    private final List<IDataScope> dataScopeList;

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private AuthService authService;

    public PermissionServiceImpl(@Inject List<IDataScope> dataScopeList) {
        this.dataScopeList = dataScopeList;
        Map<String, String> dataScopeMap = new LinkedHashMap<>();
        for (IDataScope dataScope : dataScopeList) {
            dataScopeMap.put(dataScope.name(), dataScope.display());
        }
        this.dataScopeNameMap = Collections.unmodifiableMap(dataScopeMap);
    }

    @Override
    public Permission getById(String id) {
        return easyEntityQuery.queryable(Permission.class)
                .whereById(id)
                .singleNotNull("权限不存在");
    }

    @Override
    public List<Permission> listTreeByUserId(String userId) {
        return CollectionUtil.toTree(
                easyEntityQuery.queryable(Permission.class)
                        .where(p -> {
                            p.status().eq(STATUS_ENABLED);
                            p.roleList().any(r -> {
                                r.userList().any(u -> u.userId().eq(userId));
                            });
                        })
                        .distinct() //去重
                        .toList()
        );
    }

    @Override
    public List<Permission> listTree(Object search) {
        return CollectionUtil.toTree(
                easyEntityQuery.queryable(Permission.class)
                        .whereObject(search != null, search)
                        .orderBy(p -> {
                            p.sort().asc();
                            p.createTime().desc();
                        })
                        .toList()
        );
    }

    @Override
    public List<Permission> listTreeByRoleCodes(List<String> codes) {
        return CollectionUtil.toTree(
                easyEntityQuery.queryable(Permission.class)
                        .where(p -> p.roleList().any(
                                r -> r.code().in(codes)
                        ))
                        .distinct()
                        .toList()
        );
    }

    @Override
    public List<Permission> listTreeByRoleId(String roleId) {
        return CollectionUtil.toTree(
                easyEntityQuery.queryable(Permission.class)
                        .where(p -> p.roleList().any(r -> r.id().eq(roleId)))
                        .orderBy(p -> p.id())
                        .toList()
        );
    }

    @Override
    public List<String> getPermissionIdsByRoleId(String roleId) {
        return easyEntityQuery.queryable(Permission.class)
                .where(p -> p.roleList().any(r -> r.id().eq(roleId)))
                .selectColumn(p -> p.id())
                .toList();
    }

    @Override
    @Transaction
    public void addPermission(Permission permission) {
        if (permission.getParentId() != null) {
            easyEntityQuery.queryable(Permission.class)
                    .whereById(permission.getParentId())
                    .required("父权限不存在");
        }
        easyEntityQuery.insertable(permission).executeRows();
    }

    @Override
    public void updatePermission(Permission permission) {
        if (permission.getParentId() != null) {
            easyEntityQuery.queryable(Permission.class)
                    .whereById(permission.getParentId())
                    .required("父权限不存在");
        }
        easyEntityQuery.updatable(permission).executeRows(1, "找不到权限");
        if (permission.getPermission() != null || permission.getStatus() != null) {
            authService.clearRoleCache();
        }
    }

    @Transaction
    @Override
    public void removePermissions(List<String> permissionIds) {
        ValidUtil.requireNotEmpty(permissionIds, "权限id不能为空");

        List<Permission> permissions = easyEntityQuery.queryable(Permission.class)
                .where(p -> p.id().in(permissionIds))
                .toList();

        ValidUtil.requireNotEmpty(permissions, "所有相关权限已被删除");

        for (Permission permission : permissions) { // 校验，有子权限的父权限不允许删除
            Long count = easyEntityQuery.queryable(Permission.class)
                    .where(p -> p.id().eq(permission.getId()))
                    .selectColumn(p -> p.children().count())
                    .singleNotNull("找不到权限");
            if (count > 0) {
                throw new ServiceException("权限 [" + permission.getPermission() + "] 子权限不为空");
            }
        }

        // 删除角色权限数据域绑定
        easyEntityQuery.deletable(RolePermissionDataScopeRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.permissionId().in(permissionIds))
                .executeRows();

        // 删除权限数据域
        easyEntityQuery.deletable(PermissionDataScope.class)
                .allowDeleteStatement(true)
                .where(r -> r.permissionId().in(permissionIds))
                .executeRows();

        // 删除角色权限绑定
        easyEntityQuery.deletable(RolePermissionRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.permissionId().in(permissionIds))
                .executeRows();

        // 删除权限本身
        easyEntityQuery.deletable(Permission.class)
                .allowDeleteStatement(true)
                .where(p -> {
                    p.or(() -> {
                        p.id().in(permissionIds);
                        p.and(() -> { // 同时删除孤立的数据
                            p.parentId().isNotNull();
                            p.parent().isNull();
                        });
                    });
                })
                .executeRows();

        // 清空所有角色缓存，重新获取相关缓存
        authService.clearRoleCache();
    }

    @Override
    public List<DataScopeVO> getAllDataScopes() {
        return dataScopeList
                .stream()
                .map(ds -> new DataScopeVO(ds.name(), ds.display()))
                .collect(Collectors.toList());
    }

    @Override
    public List<DataScopeVO> getPermissionDataScopes(String permissionId) {
        return easyEntityQuery.queryable(PermissionDataScope.class)
                .where(p -> p.permissionId().eq(
                        ValidUtil.requireString(permissionId, "权限编号不能为空")
                ))
                .selectColumn(p -> p.dataScope())
                .toList()
                .stream()
                .filter(dataScopeNameMap::containsKey) // 剔除不合法的权限域
                .map(ds -> new DataScopeVO(ds, dataScopeNameMap.get(ds)))
                .collect(Collectors.toList());
    }

    @Transaction
    @Override
    public void bindPermissionDataScope(String permissionId, List<String> dataScopes) {
        Permission permission = easyEntityQuery.queryable(Permission.class)
                .whereById(permissionId)
                .singleNotNull("找不到权限: [" + permissionId + "]");
        if (!permission.getType().equals(PERMISSION_BUTTON)) {
            throw new ServiceException("非菜单权限不能设置数据域");
        }

        dataScopes.forEach(ds -> {
            if (!dataScopeNameMap.containsKey(ds)) {
                throw new ServiceException("非法的数据域: " + ds);
            }
        });
        // 删除原数据
        easyEntityQuery.deletable(PermissionDataScope.class)
                .allowDeleteStatement(true)
                .where(p -> p.permissionId().eq(permissionId))
                .executeRows();
        // 插入新数据
        easyEntityQuery.insertable(
                dataScopes.stream()
                        .map(ds -> {
                            PermissionDataScope pds = new PermissionDataScope();
                            pds.setDataScope(ds);
                            pds.setPermissionId(permissionId);
                            return pds;
                        })
                        .collect(Collectors.toList())
        ).executeRows();
    }
}
