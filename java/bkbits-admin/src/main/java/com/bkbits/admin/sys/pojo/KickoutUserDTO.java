package com.bkbits.admin.sys.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.noear.solon.validation.annotation.NotBlank;
import org.noear.solon.validation.annotation.NotNull;

@ApiModel("强制下线参数")
@Data
public class KickoutUserDTO {
    @ApiModelProperty("用户id")
    @NotNull
    @NotBlank
    private String userId;

    @ApiModelProperty(value = "在线id", notes = "为空时表示强制用户所有终端下线")
    private String onlineId;
}
