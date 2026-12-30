//package com.bkbits.admin.config.easyquery;
//
//import com.bkbits.dbo.entity.Dept;
//import com.easy.query.core.api.SQLClientApiFactory;
//import com.easy.query.core.basic.api.select.ClientQueryable;
//import com.easy.query.core.basic.extension.conversion.ColumnValueSQLConverter;
//import com.easy.query.core.basic.extension.conversion.SQLPropertyConverter;
//import com.easy.query.core.basic.jdbc.parameter.SQLParameter;
//import com.easy.query.core.context.QueryRuntimeContext;
//import com.easy.query.core.expression.parser.core.available.TableAvailable;
//import com.easy.query.core.expression.parser.core.base.SimpleEntitySQLTableOwner;
//import com.easy.query.core.metadata.ColumnMetadata;
//import org.jspecify.annotations.NonNull;
//
//public class DeptNameChainSqlConverter implements ColumnValueSQLConverter {
//    @Override
//    public boolean isRealColumn() {
//        return false;
//    }
//
//    @Override
//    public void selectColumnConvert(@NonNull TableAvailable table, @NonNull ColumnMetadata columnMetadata, @NonNull SQLPropertyConverter sqlPropertyConverter, @NonNull QueryRuntimeContext runtimeContext) {
//        SQLClientApiFactory sqlClientApiFactory = runtimeContext.getSQLClientApiFactory();
//        ClientQueryable<Dept> queryable = sqlClientApiFactory.createQueryable(Dept.class, runtimeContext);
//
//        ClientQueryable<Long> deptNameChainQuery =
//
//                queryable.where(d -> d.eq(new SimpleEntitySQLTableOwner<>(table), "parentId", "deptId"))
//                        .asTreeCTE()
//                        .select(String.class, d -> runtimeContext.fx().concat(
//                                "name",
//                                "name"
//                        ));
//
//        sqlPropertyConverter.sqlNativeSegment("{0}", context -> {
//            context.expression(deptNameChainQuery);
//            context.setAlias(columnMetadata.getName());
//        });
//    }
//
//    @Override
//    public void propertyColumnConvert(@NonNull TableAvailable table, @NonNull ColumnMetadata columnMetadata, @NonNull SQLPropertyConverter sqlPropertyConverter, @NonNull QueryRuntimeContext runtimeContext) {
//        ColumnValueSQLConverter.super.propertyColumnConvert(table,
//                columnMetadata,
//                sqlPropertyConverter,
//                runtimeContext);
//    }
//
//    @Override
//    public void valueConvert(@NonNull TableAvailable table, @NonNull ColumnMetadata columnMetadata, @NonNull SQLParameter sqlParameter, @NonNull SQLPropertyConverter sqlPropertyConverter, @NonNull QueryRuntimeContext runtimeContext, boolean isCompareValue) {
//
//    }
//}
