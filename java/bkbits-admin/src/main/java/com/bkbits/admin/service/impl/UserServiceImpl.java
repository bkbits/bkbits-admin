package com.bkbits.admin.service.impl;

import com.bkbits.admin.mapper.UserMapper;
import com.bkbits.admin.pojo.UserQueryDTO;
import com.bkbits.admin.pojo.UserVO;
import com.bkbits.admin.service.UserService;
import com.bkbits.core.PageQuery;
import com.bkbits.core.PageResult;
import com.bkbits.dbo.entity.User;
import com.bkbits.dbo.entity.UserDeptRel;
import com.bkbits.dbo.entity.UserRoleRel;
import com.bkbits.encrypt.IPasswordEncrypt;
import com.bkbits.orm.EasyPager;
import com.bkbits.orm.PageUtil;
import com.bkbits.util.StringUtil;
import com.bkbits.util.ValidUtil;
import com.easy.query.api.proxy.client.EasyEntityQuery;
import org.noear.solon.annotation.Component;
import org.noear.solon.annotation.Inject;
import org.noear.solon.data.annotation.Transaction;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class UserServiceImpl implements UserService {

    @Inject
    private EasyEntityQuery easyEntityQuery;

    @Inject
    private IPasswordEncrypt passwordEncrypt;

    @Override
    @Transaction
    public void add(User user, String deptId) {
        ValidUtil.requireNotNull(user, "用户不能为空");
        String checkedDeptId = StringUtil.trim(deptId);
        if (StringUtil.isNotEmpty(checkedDeptId)) {
            user.setLastDeptId(checkedDeptId);
        }
        if (easyEntityQuery.insertable(user).executeRows() != 1) {
            throw new IllegalStateException("创建用户失败");
        }
        if (StringUtil.isNotEmpty(checkedDeptId)) {
            UserDeptRel rel = new UserDeptRel();
            rel.setUserId(user.getUserId());
            rel.setDeptId(checkedDeptId);
            easyEntityQuery.insertable(rel).executeRows();
        }
    }

    @Override
    public User getByUserId(String userId) {
        return easyEntityQuery.queryable(User.class)
                .include(o -> o.roleList())
                .whereById(ValidUtil.requireString(userId, "用户编号不能为空"))
                .singleOrNull();
    }

    @Override
    public User getByUserName(String userName) {
        return easyEntityQuery.queryable(User.class)
                .where(o -> o.userName().eq(ValidUtil.requireString(userName, "用户名不能为空")))
                .singleOrNull();
    }

    @Override
    public User getByPhone(String phone) {
        return easyEntityQuery.queryable(User.class)
                .where(o -> o.phone().eq(ValidUtil.requireString(phone, "手机号不能为空")))
                .singleOrNull();
    }

    @Override
    public User getByEmail(String email) {
        return easyEntityQuery.queryable(User.class)
                .where(o -> o.email().eq(ValidUtil.requireString(email, "邮箱不能为空")))
                .singleOrNull();
    }

    @Override
    public List<User> listByDeptId(String deptId) {
        String checkedDeptId = ValidUtil.requireString(deptId, "部门编号不能为空");
        List<String> userIds = easyEntityQuery.queryable(UserDeptRel.class)
                .where(r -> r.deptId().eq(checkedDeptId))
                .selectColumn(r -> r.userId())
                .toList();
        if (userIds.isEmpty()) {
            return List.of();
        }
        return easyEntityQuery.queryable(User.class)
                .where(o -> o.userId().in(userIds))
                .orderBy(o -> o.userId().asc())
                .toList();
    }

    @Override
    public PageResult<UserVO> pageUsers(UserQueryDTO query, PageQuery pageQuery) {
        return easyEntityQuery.queryable(User.class)
                .whereObject(query)
                .orderBy(u -> u.userId().desc())
                .selectAutoInclude(UserVO.class)
                .toPageResult(PageUtil.of(pageQuery.getPage(), pageQuery.getPageSize()));
    }

    @Override
    @Transaction
    public void update(User user) {
        easyEntityQuery.updatable(user).executeRows(1, "更新用户失败");
    }

    @Transaction
    @Override
    public void updatePassword(String userId, String password) {
        ValidUtil.requireNotNull(userId, "用户编号不能为空");
        ValidUtil.requireNotNull(password, "密码不能为空");

        String oldPasswordHash = easyEntityQuery.queryable(User.class)
                .whereById(userId)
                .selectColumn(u -> u.password())
                .singleNotNull("找不到用户");

        ValidUtil.requireTrue(passwordEncrypt.match(password, oldPasswordHash), "原密码不匹配");
        String passwordHash = passwordEncrypt.hash(password);
        easyEntityQuery.updatable(User.class)
                .whereById(userId)
                .setColumns(u -> u.password().set(passwordHash))
                .executeRows(1, "找不到用户: " + userId);
    }

    @Override
    public void removeById(String userId) {
        String checkedUserId = ValidUtil.requireString(userId, "用户编号不能为空");
        // 逻辑删除用户数据
        easyEntityQuery.deletable(User.class)
                .whereById(checkedUserId)
                .executeRows(1, "删除用户失败");
    }

}
