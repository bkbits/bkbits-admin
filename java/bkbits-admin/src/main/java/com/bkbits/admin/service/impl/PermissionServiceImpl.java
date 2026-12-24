package com.bkbits.admin.service.impl;

import com.bkbits.admin.bootstrap.MenuRegistry;
import com.bkbits.admin.pojo.DataScopeVO;
import com.bkbits.admin.service.PermissionService;
import com.bkbits.core.Result;
import com.bkbits.dbo.constants.BaseConstants;
import com.bkbits.dbo.entity.Permission;
import com.bkbits.dbo.entity.RolePermissionDataScope;
import com.bkbits.dbo.entity.RolePermissionRel;
import com.bkbits.util.CollectionUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import com.easy.query.core.annotation.EasyQueryTrack;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.core.exception.StatusException;
import org.noear.solon.data.annotation.CacheRemove;
import org.noear.solon.data.annotation.Transaction;

import java.util.List;

@Component
public class PermissionServiceImpl implements PermissionService, BaseConstants {

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private MenuRegistry menuRegistry;

    @Override
    public Permission getById(String id) {
        return easyEntityQuery.queryable(Permission.class)
                .whereById(id)
                .singleNotNull("权限不存在");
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
    public List<Permission> listTreeByRoleId(String roleId) {
        return CollectionUtil.toTree(
                easyEntityQuery.queryable(Permission.class)
                        .where(p -> p.roleList().any(
                                r -> r.id().eq(roleId)
                        ))
                        .toList()
        );
    }

    @CacheRemove(tags = CACHE_TAG_AUTH)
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

    @CacheRemove(tags = CACHE_TAG_AUTH)
    @Override
    public void updatePermission(Permission permission) {
        if (permission.getParentId() != null) {
            easyEntityQuery.queryable(Permission.class)
                    .whereById(permission.getParentId())
                    .required("父权限不存在");
        }
        easyEntityQuery.updatable(permission).executeRows(1, "找不到权限");
    }

    @CacheRemove(tags = CACHE_TAG_AUTH)
    @Transaction
    @Override
    public void removePermissions(List<String> permissionIds) {
        ValidUtil.requireNotEmpty(permissionIds, "权限id不能为空");

        List<Permission> permissions = easyEntityQuery.queryable(Permission.class)
                .where(p -> p.id().in(permissionIds))
                .toList();

        ValidUtil.requireNotEmpty(permissions, "所有相关权限也被删除");

        for (Permission permission : permissions) {
            Long count = easyEntityQuery.queryable(Permission.class)
                    .where(p -> p.id().eq(permission.getId()))
                    .selectColumn(p -> p.children().count())
                    .singleNotNull("找不到权限");
            if (count > 0) {
                throw new StatusException("权限 [" + permission.getName() + "] 子权限不为空", Result.CODE_FAILURE);
            }
        }

        easyEntityQuery.deletable(RolePermissionDataScope.class)
                .allowDeleteStatement(true)
                .where(r -> r.permissionId().in(permissionIds))
                .executeRows();
        easyEntityQuery.deletable(RolePermissionRel.class)
                .allowDeleteStatement(true)
                .where(r -> r.permissionId().in(permissionIds))
                .executeRows();
        easyEntityQuery.deletable(RolePermissionDataScope.class)
                .allowDeleteStatement(true)
                .where(r -> r.permissionId().in(permissionIds))
                .executeRows();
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
    }

    @Override
    public List<DataScopeVO> listDataScopes(String permissionId) {
        Permission permission = easyEntityQuery.queryable(Permission.class)
                .whereById(ValidUtil.requireString(permissionId, "权限编号不能为空"))
                .singleNotNull("权限不存在");
        return menuRegistry.listDataScopes(permission.getPermission());
    }
}
