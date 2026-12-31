package com.bkbits.admin.sys.pojo;

import com.bkbits.auth.LoginUser;
import com.bkbits.dbo.entity.Permission;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@ApiModel("登录信息")
@Data
public class LoginInfoVO {
    @ApiModelProperty("登录用户信息")
    private LoginUser loginUser;

    @ApiModelProperty("用户权限信息")
    private List<Permission> permissions;
}
