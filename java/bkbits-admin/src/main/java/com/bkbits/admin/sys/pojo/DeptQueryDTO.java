package com.bkbits.admin.sys.pojo;


import com.easy.query.core.annotation.EasyWhereCondition;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 部门查询参数。
 * {@link com.bkbits.dbo.entity.Dept }
 *
 * @author lkq
 * @easy-query-dto schema: request
 */
@ApiModel("部门查询参数")
@Data
public class DeptQueryDTO {
    @ApiModelProperty("部门编号")
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL)
    private String deptId;

    @ApiModelProperty(value = "父级部门编号", notes = "为空表示顶级部门")
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL)
    private String parentId;

    @ApiModelProperty("部门名称")
    @EasyWhereCondition
    private String name;

    @ApiModelProperty(value = "状态", notes = "E=启用,D=禁用")
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL)
    private String status;


}
