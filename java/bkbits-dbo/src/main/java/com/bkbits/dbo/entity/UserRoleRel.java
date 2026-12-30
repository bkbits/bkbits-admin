package com.bkbits.dbo.entity;

import com.bkbits.dbo.entity.proxy.UserRoleRelProxy;
import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@ApiModel("用户角色关联")
@Data
@FieldNameConstants
@Table
@EntityProxy
public class UserRoleRel implements ProxyEntityAvailable<UserRoleRel, UserRoleRelProxy>, Serializable {

    @ApiModelProperty("关联用户id")
    @Column(primaryKey = true)
    private String userId;

    @ApiModelProperty("关联角色id")
    @Column(primaryKey = true)
    private String roleId;
}
