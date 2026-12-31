package com.bkbits.auth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OnlineTerminal {
    @ApiModelProperty(value = "在线id")
    private String onlineId;

    @ApiModelProperty(value = "令牌", notes = "令牌为脱敏令牌")
    private String token;

    @ApiModelProperty("登录时间")
    private LocalDateTime loginTime;

    @ApiModelProperty("登录ip")
    private String ip;

    @ApiModelProperty("登录设备")
    private String device;

    @ApiModelProperty("部门id")
    private String deptId;
}
