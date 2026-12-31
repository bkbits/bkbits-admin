package com.bkbits.admin.sys.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.noear.solon.validation.annotation.NotBlank;

/**
 * 通用编号参数。
 *
 * @author lkq
 * @easy-query-dto schema: request
 */
@Data
@ApiModel("通用编号参数")
public class IdDTO {
    @ApiModelProperty("编号")
    @NotBlank
    private String id;
}
