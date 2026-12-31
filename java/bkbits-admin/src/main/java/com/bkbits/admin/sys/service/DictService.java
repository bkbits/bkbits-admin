package com.bkbits.admin.sys.service;

import com.bkbits.dbo.entity.Dict;
import com.bkbits.dbo.entity.DictValue;

import java.util.List;

/**
 * 系统字典服务。
 */
public interface DictService {

    /**
     * 新增系统字典。
     *
     * @param dict 字典信息
     */
    void add(Dict dict);

    /**
     * 按字典Id询字典及其字典值
     *
     * @param dictId
     * @return
     */
    Dict getById(String dictId);

    /**
     * 按字典键查询字典及其字典值。
     *
     * @param name 字典键
     * @return 字典；不存在时返回 {@code null}
     */
    Dict getByName(String name);

    /**
     * 更新系统字典。
     *
     * @param dict 待更新的字典信息
     */
    void update(Dict dict);

    /**
     * 按编号删除字典及其全部字典值。
     *
     * @param dictId 字典编号
     */
    void removeById(String dictId);

    /**
     * 获取所有字典值
     *
     * @param dictId 字典id
     * @return 字典值列表
     */
    List<DictValue> getValuesById(String dictId);

    /**
     * 添加字典值
     *
     * @param value 值
     */
    void addValue(DictValue value);

    /**
     * 修改字典值
     *
     * @param value 值
     */
    void updateValue(DictValue value);

    /**
     * 删除所有字典对应的值
     *
     * @param valueIds 值id列表
     */
    void removeValue(List<String> valueIds);
}
