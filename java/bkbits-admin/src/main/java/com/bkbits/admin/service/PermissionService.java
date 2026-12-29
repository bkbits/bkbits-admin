package com.bkbits.admin.service;

import com.bkbits.admin.pojo.DataScopeVO;
import com.bkbits.dbo.entity.Permission;

import java.util.Arrays;
import java.util.List;

/**
 * 权限服务。
 */
public interface PermissionService {

    /**
     * 按编号查询权限。
     *
     * @param id 权限编号
     * @return 权限；不存在时抛异常
     */
    Permission getById(String id);

    /**
     * 查询权限树。
     *
     * @param search 查询条件；非空时按条件过滤
     * @return 权限树根节点列表
     */
    List<Permission> listTree(Object search);

    /**
     * 查询指定角色关联的权限树。
     *
     * @param codes 角色编号
     * @return 权限树根节点列表
     */
    List<Permission> listTreeByRoleCodes(List<String> codes);

    /**
     * 新增权限。
     *
     * @param permission 权限信息
     */
    void addPermission(Permission permission);

    /**
     * 更新权限。
     *
     * @param permission 待更新的权限信息
     */
    void updatePermission(Permission permission);

    /**
     * 按编号批量删除权限及其关联关系。
     *
     * @param permissionIds 权限编号集合
     */
    void removePermissions(List<String> permissionIds);

    /**
     * 按编号删除权限及其关联关系。
     *
     * @param permissionIds 权限编号（可变参数）
     */
    default void removePermissions(String... permissionIds) {
        removePermissions(Arrays.asList(permissionIds));
    }


    /**
     * 获取权限数据域
     *
     * @param permissionId 权限id
     * @return
     */
    List<DataScopeVO> getPermissionDataScopes(String permissionId);

    /**
     * 绑定数据域到权限
     *
     * @param permissionId 权限编号
     * @param dataScope    数据域
     */
    void bindPermissionDataScope(String permissionId, List<String> dataScope);
}