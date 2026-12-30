package com.bkbits.dbo.entity;

import com.bkbits.dbo.entity.proxy.RolePermissionRelProxy;
import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@ApiModel("角色权限关联")
@Data
@FieldNameConstants
@Table
@EntityProxy
public class RolePermissionRel implements ProxyEntityAvailable<RolePermissionRel, RolePermissionRelProxy>, Serializable {
    @ApiModelProperty("关联角色id")
    @Column(primaryKey = true)
    private String roleId;

    @ApiModelProperty("关联权限id")
    @Column(primaryKey = true)
    private String permissionId;
}
