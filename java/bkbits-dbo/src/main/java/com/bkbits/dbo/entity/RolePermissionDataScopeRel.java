package com.bkbits.dbo.entity;

import com.bkbits.dbo.entity.proxy.RolePermissionDataScopeRelProxy;
import com.bkbits.orm.IGenId;
import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@ApiModel("角色数据域关联")
@Data
@FieldNameConstants
@Table
@EntityProxy
public class RolePermissionDataScopeRel
        implements IGenId, ProxyEntityAvailable<RolePermissionDataScopeRel, RolePermissionDataScopeRelProxy>, Serializable {
    @Column(primaryKey = true)
    private String id;

    @ApiModelProperty("关联角色id")
    private String roleId;

    @ApiModelProperty("权限id")
    private String permissionId;

    @ApiModelProperty("数据域")
    private String dataScope;
}
