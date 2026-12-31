package com.bkbits.admin.sys.pojo;


import com.easy.query.core.annotation.EasyWhereCondition;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 权限查询参数。
 * {@link com.bkbits.dbo.entity.Permission }
 *
 * @author lkq
 * @easy-query-dto schema: request
 */
@Data
public class PermissionQueryDTO {


    @ApiModelProperty("主键id")
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL)
    private String id;

    @ApiModelProperty(value = "父级权限", notes = "为空表示顶级权限")
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL)
    private String parentId;

    @ApiModelProperty(value = "权限类型", notes = "D=目录,M=菜单,B=按钮")
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL)
    private String type;

    @ApiModelProperty(value = "权限", notes = "权限应该用 '.' 作为分隔符")
    @EasyWhereCondition
    private String permission;

    @ApiModelProperty("名称")
    @EasyWhereCondition
    private String label;

    @ApiModelProperty("组件")
    @EasyWhereCondition
    private String component;

    @ApiModelProperty(value = "状态", notes = "E=启用,D=禁用")
    @EasyWhereCondition
    private String status;
}
