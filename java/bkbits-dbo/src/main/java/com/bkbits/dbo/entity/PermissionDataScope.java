package com.bkbits.dbo.entity;

import com.bkbits.dbo.entity.proxy.PermissionDataScopeProxy;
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

@ApiModel("权限数据域")
@Data
@FieldNameConstants
@Table
@EntityProxy
public class PermissionDataScope implements IGenId, ProxyEntityAvailable<PermissionDataScope, PermissionDataScopeProxy>, Serializable {
    @Column(primaryKey = true)
    private String id;

    @ApiModelProperty("所属权限")
    private String permissionId;

    @ApiModelProperty("数据域")
    private String dataScope;
}
