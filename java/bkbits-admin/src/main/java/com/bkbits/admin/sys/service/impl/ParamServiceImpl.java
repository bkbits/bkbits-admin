package com.bkbits.admin.sys.service.impl;

import com.bkbits.admin.sys.service.ParamService;
import com.bkbits.dbo.entity.Param;
import com.bkbits.util.StringUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.Cache;
import org.noear.solon.data.annotation.CacheRemove;
import org.noear.solon.data.annotation.Transaction;

import java.util.List;
import java.util.function.Function;

@Component
public class ParamServiceImpl implements ParamService {

    private static final String CACHE_PREFIX = "cache:sys:param:";
    private static final String CACHE_TAG = "AdminParam";

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private ParamServiceImpl paramService;

    @Override
    public void add(Param param) {
        easyEntityQuery.insertable(param).executeRows();
    }

    @Override
    public Param getById(String id) {
        return easyEntityQuery.queryable(Param.class)
                .whereById(id)
                .singleNotNull("找不到参数");
    }

    @Override
    @Cache(key = CACHE_PREFIX + "${name}",
            tags = CACHE_TAG,
            seconds = 3600)
    public Param getByName(String name) {
        return easyEntityQuery.queryable(Param.class)
                .where(o -> o.name().eq(ValidUtil.requireString(name, "参数键不能为空")))
                .singleOrNull();
    }

    /**
     * 按参数键查询参数值，不存在时返回 null。
     */
    private String getStringOrNull(String name) {
        Param param = getByName(name);
        if (param == null) {
            return null;
        }
        return param.getValue();
    }

    /**
     * 按参数键查询并解析为指定类型，值缺失或解析失败时返回默认值。
     */
    private <T> T getAndParse(String name, T defaultValue, Function<String, T> parser) {
        String value = StringUtil.trim(paramService.getStringOrNull(name));
        if (StringUtil.isBlank(value)) {
            return defaultValue;
        }

        try {
            return parser.apply(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    public String getString(String name, String defaultValue) {
        String value = getStringOrNull(name);
        return value == null ? defaultValue : value;
    }

    @Override
    public int getInt(String name, int defaultValue) {
        return getAndParse(name, defaultValue, Integer::parseInt);
    }

    @Override
    public long getLong(String name, long defaultValue) {
        return getAndParse(name, defaultValue, Long::parseLong);
    }

    @Override
    public double getDouble(String name, double defaultValue) {
        return getAndParse(name, defaultValue, Double::parseDouble);
    }

    @Override
    public boolean getBoolean(String name, boolean defaultValue) {
        return getAndParse(name, defaultValue, Boolean::parseBoolean);
    }

    @Override
    public List<Param> list() {
        return easyEntityQuery.queryable(Param.class)
                .orderBy(o -> {
                    o.sort().asc();
                    o.createTime().asc();
                })
                .toList();
    }

    @Override
    @CacheRemove(keys = CACHE_PREFIX + "#{param.name}")
    public void update(Param param) {
        ValidUtil.requireNotNull(param, "系统参数不能为空");
        ValidUtil.requireString(param.getName(), "参数编号不能为空");
        easyEntityQuery.updatable(param)
                .executeRows(1, "更新系统参数失败");
    }

    @Override
    @CacheRemove(keys = CACHE_PREFIX + "#{name}")
    public void removeByName(String name) {
        easyEntityQuery.deletable(Param.class)
                .allowDeleteStatement(true)
                .whereById(ValidUtil.requireString(name, "参数编号不能为空"))
                .executeRows(1, "删除系统参数失败");
    }

    @Transaction
    @Override
    public void removeById(String id) {
        String name = easyEntityQuery.queryable(Param.class)
                .whereById(id)
                .selectColumn(p -> p.name())
                .singleNotNull("找不到参数");
        removeByName(name);
    }
}
