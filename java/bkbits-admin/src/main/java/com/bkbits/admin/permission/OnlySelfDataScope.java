package com.bkbits.admin.permission;

import com.bkbits.auth.LoginUtil;
import com.bkbits.orm.ICreateBy;
import com.easy.query.core.expression.parser.core.base.WherePredicate;
import com.easy.query.core.expression.sql.builder.LambdaEntityExpressionBuilder;
import org.jspecify.annotations.NonNull;
import org.noear.solon.annotation.Component;

@Component
public class OnlySelfDataScope implements IDataScope {
    public static final String NAME = "OnlySelf";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public boolean apply(@NonNull Class<?> entityClass) {
        return entityClass.isAssignableFrom(ICreateBy.class);
    }

    @Override
    public String display() {
        return "仅用户自身";
    }

    @Override
    public void configure(
            Class<?> entityClass,
            LambdaEntityExpressionBuilder lambdaEntityExpressionBuilder,
            WherePredicate<Object> wherePredicate) {
        wherePredicate.eq("createBy", LoginUtil.getLoginUserId());
    }
}
