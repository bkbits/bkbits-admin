package com.bkbits.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bkbits.admin.mapper.PermissionMapper;
import com.bkbits.admin.pojo.*;
import com.bkbits.admin.service.PermissionService;
import com.bkbits.core.Result;
import com.bkbits.dbo.entity.Permission;
import com.bkbits.logging.annotations.Log;
import com.bkbits.util.CollectionUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.noear.solon.annotation.*;
import org.noear.solon.validation.annotation.Valid;
import org.noear.solon.validation.annotation.Validated;

import java.util.List;

/**
 * 权限控制器。
 */
@Api("权限接口")
@Controller
@Mapping("/api/sys/permission")
@Valid
public class PermissionController {

    @Inject
    private PermissionService permissionService;

    @Inject
    private EasyEntityQuery easyEntityQuery;

    /**
     * 新增权限。
     *
     * @param dto 权限输入参数
     * @return 操作结果
     */
    @ApiOperation("新增权限")
    @Post
    @Mapping("/add")
    @SaCheckPermission("admin.permission.add")
    @Log(value = "新增菜单", module = "菜单管理", type = Log.INSERT, args = true)
    public Result<Void> addPermission(@Validated @Body PermissionAddDTO dto) {
        permissionService.addPermission(PermissionMapper.INSTANCE.toPermissionEntity(dto));
        return Result.ok();
    }

    /**
     * 按编号查询权限及其数据权限。
     *
     * @param id 权限编号
     * @return 权限；不存在时返回 null
     */
    @ApiOperation("按编号查询权限")
    @Get
    @Mapping("/getById")
    @SaCheckPermission("admin.permission.query")
    public Result<Permission> getPermissionById(
            @ApiParam("权限编号") @Param("id") String id) {
        return Result.ok(permissionService.getById(id));
    }

    /**
     * 查询全部权限。
     *
     * @return 权限列表
     */
    @ApiOperation("查询全部权限")
    @Get
    @Mapping("/list")
    @SaCheckPermission("admin.permission.query")
    public Result<List<Permission>> listPermissions(PermissionQueryDTO dto) {
        return Result.ok(
                CollectionUtil.toTree(
                        easyEntityQuery.queryable(Permission.class)
                                .whereObject(dto)
                                .orderBy(p -> {
                                    p.parentId().asc();
                                    p.sort().asc();
                                    p.createTime().asc();
                                })
                                .toList()
                )
        );
    }

    /**
     * 更新权限。
     *
     * @param dto 权限输入参数
     * @return 操作结果
     */
    @ApiOperation("更新权限")
    @Post
    @Mapping("/update")
    @SaCheckPermission("admin.permission.update")
    @Log(value = "编辑菜单", module = "菜单管理", type = Log.UPDATE, args = true)
    public Result<Void> updatePermission(@Validated @Body PermissionUpdateDTO dto) {
        permissionService.updatePermission(PermissionMapper.INSTANCE.toPermissionEntity(dto));
        return Result.ok();
    }

    /**
     * 删除权限及其角色关联。
     *
     * @param dto 编号参数
     * @return 操作结果
     */
    @ApiOperation("删除权限")
    @Post
    @Mapping("/remove")
    @SaCheckPermission("admin.permission.remove")
    @Log(value = "删除菜单", module = "菜单管理", type = Log.DELETE, args = true)
    public Result<Void> removePermission(@Validated @Body IdsDTO dto) {
        permissionService.removePermissions(dto.getIds());
        return Result.ok();
    }


    @ApiOperation("查询所有可选数据域")
    @Get
    @Mapping("/dataScope/listAll")
    @SaCheckPermission("admin.permission.query")
    public Result<List<DataScopeVO>> listSelected() {
        return Result.ok(permissionService.getAllDataScopes());
    }

    /**
     * 查询指定菜单权限可选的数据域。
     *
     * @param permissionId 菜单权限编号
     * @return 数据域列表
     */
    @ApiOperation("查询菜单权限可选数据域")
    @Get
    @Mapping("/dataScope/list")
    @SaCheckPermission("admin.permission.query")
    public Result<List<DataScopeVO>> listDataScopes(
            @ApiParam("菜单权限编号") @Param("permissionId") String permissionId) {
        return Result.ok(permissionService.getPermissionDataScopes(permissionId));
    }

    @ApiOperation("绑定菜单权限数据域")
    @Post
    @Mapping("/dataScope/bind")
    @SaCheckPermission("admin.permission.update")
    public Result<Void> bindDataScopes(@Body BindPermissionDataScopeDTO dto) {
        permissionService.bindPermissionDataScope(dto.getPermissionId(), dto.getDataScopes());
        return Result.ok();
    }
}
