package com.bkbits.admin.sys.service.impl;

import com.bkbits.admin.sys.service.DeptService;
import com.bkbits.dbo.entity.Dept;
import com.bkbits.util.CollectionUtil;
import com.bkbits.util.StringUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;

import java.util.List;

@Component
public class DeptServiceImpl implements DeptService {

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Override
    public void add(Dept dept) {
        easyEntityQuery.insertable(dept).executeRows();
    }

    @Override
    public Dept getById(String deptId) {
        return easyEntityQuery.queryable(Dept.class)
                .whereById(ValidUtil.requireString(deptId, "部门编号不能为空"))
                .singleOrNull();
    }

    @Override
    public List<Dept> listTree(Object search) {
        return CollectionUtil.toTree(
                easyEntityQuery.queryable(Dept.class)
                        .whereObject(search != null, search)
                        .orderBy(d -> {
                            d.sort().asc();
                            d.deptId().asc();
                        })
                        .toList()
        );
    }

    @Override
    public List<Dept> listByParentId(String parentId) {
        String parentIdTrim = StringUtil.trim(parentId);
        return easyEntityQuery.queryable(Dept.class)
                .where(o -> {
                    if (StringUtil.isEmpty(parentIdTrim)) {
                        o.parentId().isNull();
                    } else {
                        o.parentId().eq(parentIdTrim);
                    }
                })
                .orderBy(o -> {
                    o.sort().asc();
                    o.deptId().asc();
                })
                .toList();
    }

    @Override
    public void update(Dept dept) {
        easyEntityQuery.updatable(dept)
                .executeRows(1, "更新部门失败");
    }

    @Override
    public void removeById(String deptId) {
        easyEntityQuery.deletable(Dept.class)
                .whereById(ValidUtil.requireString(deptId, "部门编号不能为空"))
                .executeRows(1, "删除部门失败");
    }

}
