package com.bkbits.admin.sys.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.noear.solon.validation.annotation.NotBlank;

@ApiModel("修改自身密码参数")
@Data
public class ModifyMyPasswordDTO {
    @ApiModelProperty("原密码")
    @NotBlank
    private String oldPassword;
    @ApiModelProperty("新密码")
    @NotBlank
    private String newPassword;
}
