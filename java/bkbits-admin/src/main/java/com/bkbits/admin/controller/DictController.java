package com.bkbits.admin.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.bkbits.admin.mapper.DictMapper;
import com.bkbits.admin.pojo.*;
import com.bkbits.admin.service.DictService;
import com.bkbits.core.PageResult;
import com.bkbits.core.Result;
import com.bkbits.dbo.entity.Dict;
import com.bkbits.logging.annotations.Log;
import com.bkbits.orm.PageUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.noear.solon.annotation.*;
import org.noear.solon.validation.annotation.Valid;
import org.noear.solon.validation.annotation.Validated;

import java.util.List;

/**
 * 系统字典控制器。
 */
@Api("系统字典接口")
@Controller
@Mapping("/api/sys/dict")
@Valid
public class DictController {

    @Inject
    private DictService dictService;

    @Inject
    private EasyEntityQuery easyEntityQuery;

    /**
     * 分页查询系统字典。
     *
     * @param dto 查询参数
     * @return 分页结果
     */
    @ApiOperation("分页查询系统字典")
    @Get
    @Mapping("/query")
    @SaCheckPermission("admin.dict.query")
    public PageResult<Dict> query(DictQueryDTO dto) {
        return easyEntityQuery.queryable(Dict.class)
                .whereObject(dto)
                .orderBy(o -> {
                    o.sort().asc();
                    o.createTime().asc();
                })
                .toPageResult(PageUtil.current());
    }

    /**
     * 按字典键查询字典及其字典值。
     *
     * @param dictId 字典键
     * @return 字典；不存在时返回 null
     */
    @ApiOperation("按字典编号查询字典")
    @Get
    @Mapping("/getById")
    @SaCheckPermission("admin.dict.query")
    public Result<DictVO> getById(@ApiParam("字典键") @Param("id") String dictId) {
        return Result.ok(DictMapper.INSTANCE.toDictVO(dictService.getById(dictId)));
    }

    /**
     * 按字典键查询字典及其字典值。
     *
     * @param name 字典键
     * @return 字典；不存在时返回 null
     */
    @ApiOperation("按字典键查询字典")
    @Get
    @Mapping("/getByName")
    @SaCheckPermission("admin.dict.query")
    public Result<DictVO> getByName(@ApiParam("字典键名") @Param("name") String name) {
        return Result.ok(DictMapper.INSTANCE.toDictVO(dictService.getByName(name)));
    }


    /**
     * 新增系统字典。
     *
     * @param dto 字典输入参数
     * @return 新增后的字典
     */
    @ApiOperation("新增系统字典")
    @Post
    @Mapping("/add")
    @SaCheckPermission("admin.dict.add")
    @Log(value = "新增字典", module = "字典管理", type = Log.INSERT)
    public Result<Void> add(@Validated @Body DictAddDTO dto) {
        dictService.add(DictMapper.INSTANCE.toDictEntity(dto));
        return Result.ok();
    }

    /**
     * 更新系统字典。
     *
     * @param dto 字典输入参数
     * @return 操作结果
     */
    @ApiOperation("更新系统字典")
    @Post
    @Mapping("/update")
    @SaCheckPermission("admin.dict.update")
    @Log(value = "编辑字典", module = "字典管理", type = Log.UPDATE)
    public Result<Void> update(@Validated @Body DictUpdateDTO dto) {
        dictService.update(DictMapper.INSTANCE.toDictEntity(dto));
        return Result.ok();
    }

    /**
     * 按编号删除字典及其全部字典值。
     *
     * @param dto 编号参数
     * @return 操作结果
     */
    @ApiOperation("删除系统字典")
    @Post
    @Mapping("/remove")
    @SaCheckPermission("admin.dict.remove")
    @Log(value = "删除字典", module = "字典管理", type = Log.DELETE)
    public Result<Void> remove(@Validated @Body IdDTO dto) {
        dictService.removeById(dto.getId());
        return Result.ok();
    }

    @ApiOperation("查询字典值列表")
    @Get
    @Mapping("/value/list")
    @SaCheckPermission("admin.dict.query")
    public Result<List<DictValueVO>> listValues(@ApiParam("字典键") @Param("dictId") String dictId) {
        return Result.ok(DictMapper.INSTANCE.toDictValueVOList(dictService.getValuesById(dictId)));
    }

    @ApiOperation("新增字典值")
    @Post
    @Mapping("/value/add")
    @SaCheckPermission("admin.dict.update")
    @Log(value = "新增字典值", module = "字典管理", type = Log.INSERT)
    public Result<Void> addValue(@Validated @Body DictValueAddDTO dto) {
        dictService.addValue(DictMapper.INSTANCE.toDictValueEntity(dto));
        return Result.ok();
    }

    @ApiOperation("更新字典值")
    @Post
    @Mapping("/value/update")
    @SaCheckPermission("admin.dict.update")
    @Log(value = "编辑字典值", module = "字典管理", type = Log.UPDATE)
    public Result<Void> updateValue(@Validated @Body DictValueUpdateDTO dto) {
        dictService.updateValue(DictMapper.INSTANCE.toDictValueEntity(dto));
        return Result.ok();
    }

    /**
     * 按编号删除字典值。
     *
     * @param dto 编号参数
     * @return 操作结果
     */
    @ApiOperation("删除字典值")
    @Post
    @Mapping("/value/remove")
    @SaCheckPermission("admin.dict.update")
    @Log(value = "删除字典值", module = "字典管理", type = Log.DELETE)
    public Result<Void> removeValue(@Validated @Body IdsDTO dto) {
        dictService.removeValue(dto.getIds());
        return Result.ok();
    }
}
