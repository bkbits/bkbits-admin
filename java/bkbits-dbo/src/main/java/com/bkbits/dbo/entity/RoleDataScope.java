package com.bkbits.dbo.entity;

import com.bkbits.dbo.entity.proxy.RoleDataScopeProxy;
import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@ApiModel("角色数据权限")
@Data
@FieldNameConstants
@Table
@EntityProxy
public class RoleDataScope implements ProxyEntityAvailable<RoleDataScope, RoleDataScopeProxy>, Serializable {
    @ApiModelProperty("角色id")
    @Column(primaryKey = true)
    private String roleId;

    @ApiModelProperty("数据域")
    @Column(primaryKey = true)
    private String dataScope;
}
