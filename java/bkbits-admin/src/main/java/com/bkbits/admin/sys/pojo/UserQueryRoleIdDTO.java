package com.bkbits.admin.sys.pojo;

import com.easy.query.core.annotation.EasyWhereCondition;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.noear.solon.validation.annotation.NotBlank;

/**
 * 用户查询参数。
 * {@link com.bkbits.dbo.entity.User }
 *
 * @author lkq
 * @easy-query-dto schema: request
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UserQueryRoleIdDTO extends UserQueryDTO {
    @ApiModelProperty("角色id")
    @NotBlank
    @EasyWhereCondition(type = EasyWhereCondition.Condition.EQUAL, propName = "roleList.id")
    private String roleId;
}
