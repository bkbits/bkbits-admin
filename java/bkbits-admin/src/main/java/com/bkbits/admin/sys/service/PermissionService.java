package com.bkbits.admin.sys.service;

import com.bkbits.admin.sys.pojo.DataScopeVO;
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
     * 查询用户权限树
     *
     * @param userId 用户id
     * @return 权限树根节点列表
     */
    List<Permission> listTreeByUserId(String userId);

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
     * 查询角色所有权限树
     *
     * @param roleId 角色id
     * @return
     */
    List<Permission> listTreeByRoleId(String roleId);

    /**
     * 查询角色包含的所有权限(包括被禁用的)
     *
     * @param roleId 角色id
     * @return
     */
    List<String> getPermissionIdsByRoleId(String roleId);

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
     * 获取所有可选数据域
     *
     * @return 数据域列表
     */
    List<DataScopeVO> getAllDataScopes();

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