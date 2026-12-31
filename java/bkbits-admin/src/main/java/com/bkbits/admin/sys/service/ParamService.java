package com.bkbits.admin.sys.service;

import com.bkbits.dbo.entity.Param;

import java.util.List;

/**
 * 系统参数服务。
 */
public interface ParamService {

    /**
     * 新增系统参数。
     *
     * @param param 参数信息
     */
    void add(Param param);

    /**
     * 按参数键查询系统参数。
     *
     * @param id 参数键
     * @return 系统参数；不存在时返回 {@code null}
     */
    Param getById(String id);

    /**
     * 按参数键查询系统参数。
     *
     * @param name 参数键
     * @return 系统参数；不存在时返回 {@code null}
     */
    Param getByName(String name);

    /**
     * 按参数键获取字符串值。
     *
     * @param name          参数键
     * @param defaultValue 默认值；参数不存在或值为空时返回
     * @return 参数值字符串；参数不存在或值为空时返回默认值
     */
    String getString(String name, String defaultValue);

    /**
     * 按参数键获取 int 值。
     *
     * @param name          参数键
     * @param defaultValue 默认值；参数不存在或格式非法时返回
     * @return 参数值转换后的 int；参数不存在或格式非法时返回默认值
     */
    int getInt(String name, int defaultValue);

    /**
     * 按参数键获取 long 值。
     *
     * @param name          参数键
     * @param defaultValue 默认值；参数不存在或格式非法时返回
     * @return 参数值转换后的 long；参数不存在或格式非法时返回默认值
     */
    long getLong(String name, long defaultValue);

    /**
     * 按参数键获取 double 值。
     *
     * @param name          参数键
     * @param defaultValue 默认值；参数不存在或格式非法时返回
     * @return 参数值转换后的 double；参数不存在或格式非法时返回默认值
     */
    double getDouble(String name, double defaultValue);

    /**
     * 按参数键获取 boolean 值。
     *
     * @param name          参数键
     * @param defaultValue 默认值；参数不存在或格式非法时返回
     * @return 参数值转换后的 boolean；参数不存在或格式非法时返回默认值
     */
    boolean getBoolean(String name, boolean defaultValue);

    /**
     * 查询全部系统参数。
     *
     * @return 系统参数列表
     */
    List<Param> list();

    /**
     * 更新系统参数。
     *
     * @param param 待更新的参数信息
     */
    void update(Param param);

    /**
     * 按编号删除系统参数。
     *
     * @param name 参数编号
     */
    void removeByName(String name);

    /**
     * 按编号删除系统参数。
     *
     * @param id 参数编号
     */
    void removeById(String id);
}
