package com.bkbits.admin.sys.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.noear.solon.validation.annotation.NotEmpty;

import java.util.List;

/**
 * 通用编号参数。
 *
 * @author lkq
 * @easy-query-dto schema: request
 */
@Data
@ApiModel("通用编号组参数")
public class IdsDTO {
    @ApiModelProperty("编号列表")
    @NotEmpty
    private List<String> ids;
}
