package com.bkbits.admin.service.impl;

import com.bkbits.admin.service.DictService;
import com.bkbits.dbo.entity.Dict;
import com.bkbits.dbo.entity.DictValue;
import com.bkbits.util.CollectionUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.Cache;
import org.noear.solon.data.annotation.CacheRemove;
import org.noear.solon.data.annotation.Transaction;

import java.util.List;

@Component
public class DictServiceImpl implements DictService {

    private static final String CACHE_TAG = "AdminDict";
    private static final String CACHE_PREFIX = "cache:sys:dict:";

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private DictServiceImpl dictService;

    @Override
    @Transaction
    public void add(Dict dict) {
        easyEntityQuery.insertable(dict).executeRows();

        if (CollectionUtil.isNotEmpty(dict.getValueList())) {
            dict.getValueList().forEach(value -> {
                value.setDictId(dict.getId());
            });
            easyEntityQuery.insertable(dict.getValueList()).executeRows();
        }
    }

    @Override
    public Dict getById(String dictId) {
        return easyEntityQuery.queryable(Dict.class)
                .whereById(dictId)
                .singleNotNull("找不到字典");
    }

    @Override
    @Cache(key = CACHE_PREFIX + "${key}", tags = CACHE_TAG, seconds = 3600)
    public Dict getByName(String name) {
        return easyEntityQuery.queryable(Dict.class)
                .include(d -> d.valueList())
                .where(o -> o.name().eq(ValidUtil.requireString(name, "字典键名不能为空")))
                .singleOrNull();
    }

    @CacheRemove(tags = CACHE_PREFIX + "${dict.dictKey}")
    @Override
    public void update(Dict dict) {
        ValidUtil.requireNotNull(dict, "系统字典不能为空");
        easyEntityQuery.updatable(dict)
                .executeRows(1, "更新系统字典失败");
    }

    @Override
    public void removeById(String dictId) {
        String checkedId = ValidUtil.requireString(dictId, "字典编号不能为空");
        Dict dict = easyEntityQuery.queryable(Dict.class)
                .whereById(dictId)
                .singleNotNull("删除系统字典失败");

        dictService.removeByKey(checkedId, dict.getName());
    }

    @Override
    public List<DictValue> getValuesById(String dictId) {
        return easyEntityQuery.queryable(DictValue.class)
                .where(d -> d.dict().id().eq(dictId))
                .toList();
    }

    @Override
    public void addValue(DictValue value) {
        easyEntityQuery.insertable(value).executeRows();
    }

    @Override
    public void updateValue(DictValue value) {
        easyEntityQuery.updatable(value).executeRows(1, "找不到字典值");
    }

    @Override
    public void removeValue(List<String> valueIds) {
        easyEntityQuery.deletable(DictValue.class)
                .allowDeleteStatement(true)
                .where(d -> d.id().in(valueIds))
                .executeRows();
    }

    @Transaction
    @CacheRemove(tags = CACHE_PREFIX + "${key}")
    public void removeByKey(String key, String dictId) {
        easyEntityQuery.deletable(Dict.class)
                .allowDeleteStatement(true)
                .whereById(dictId)
                .executeRows(1, "删除系统字典失败");
        easyEntityQuery.deletable(DictValue.class)
                .allowDeleteStatement(true)
                .where(o -> o.dictId().eq(dictId))
                .executeRows();
    }

}
