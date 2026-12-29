package com.bkbits.admin.service;

import lombok.NonNull;

import java.util.List;

public interface AuthService {
    /**
     * 移除单个用户缓存
     *
     * @param userId 用户id
     */
    void removeUserCache(String userId);

    /**
     * 清空角色缓存
     */
    void clearRoleCache();

    /**
     * 移除单个角色缓存
     *
     * @param roleId 角色id
     */
    void removeRoleCache(String roleId);


    /**
     * 获取角色代码列表
     *
     * @param userId 用户id
     * @return 角色代码
     */
    List<String> getRoleCodesByUserId(@NonNull String userId);

    /**
     * 获取角色id列表
     *
     * @param userId 用户id
     * @return 角色id
     */
    List<String> getRoleIdsByUserId(@NonNull String userId);

    /**
     * 获取用户针对某个菜单权限的数据域
     *
     * @param userId         用户id
     * @param permissionName 权限名称
     * @return 数据域列表
     */
    List<String> getUserPermissionDataScopes(@NonNull String userId, @NonNull String permissionName);

    /**
     * 获取角色权限名称列表
     *
     * @param roleId 角色id
     * @return 权限名列表
     */
    List<String> getPermissionNamesByRoleId(@NonNull String roleId);

    /**
     * 获取用户所有权限名
     *
     * @param userId 用户id
     * @return 权限名称
     */
    List<String> getPermissionNamesByUserId(@NonNull String userId);
}
