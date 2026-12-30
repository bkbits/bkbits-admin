package com.bkbits.dbo.entity;

import com.bkbits.dbo.entity.proxy.UserDeptRelProxy;
import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;

@ApiModel("用户部门关系表")
@Data
@FieldNameConstants
@Table
@EntityProxy
public class UserDeptRel implements ProxyEntityAvailable<UserDeptRel, UserDeptRelProxy>, Serializable {
    @ApiModelProperty("用户id")
    @Column(primaryKey = true)
    private String userId;

    @ApiModelProperty("部门id")
    @Column(primaryKey = true)
    private String deptId;
}
