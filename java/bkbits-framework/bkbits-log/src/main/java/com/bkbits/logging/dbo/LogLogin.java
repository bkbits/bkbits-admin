package com.bkbits.logging.dbo;

import com.bkbits.logging.dbo.proxy.LogLoginProxy;
import com.bkbits.orm.ICreateBy;
import com.bkbits.orm.IGenId;
import com.easy.query.core.annotation.Column;
import com.easy.query.core.annotation.EntityProxy;
import com.easy.query.core.annotation.Table;
import com.easy.query.core.proxy.ProxyEntityAvailable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;

import java.io.Serializable;
import java.time.LocalDateTime;

@ApiModel("登录日志记录")
@Data
@Table
@EntityProxy
@FieldNameConstants
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogLogin implements IGenId, ICreateBy, ProxyEntityAvailable<LogLogin, LogLoginProxy>, Serializable {
    @ApiModelProperty("日志编号")
    @Column(primaryKey = true)
    private String id;

    @ApiModelProperty(value = "登录类型", notes = "I=登录, O=注销")
    private String type;

    @ApiModelProperty("操作是否成功")
    private Boolean succeed;

    @ApiModelProperty("失败原因")
    private String failReason;

    @ApiModelProperty("操作ip")
    private String ip;

    @ApiModelProperty("操作设备")
    private String device;

    @ApiModelProperty("UserAgent")
    private String userAgent;

    @ApiModelProperty("花费时间")
    private Integer costTime;

    @ApiModelProperty("操作者")
    private String createBy;

    @ApiModelProperty("操作时间")
    private LocalDateTime createTime;
}
