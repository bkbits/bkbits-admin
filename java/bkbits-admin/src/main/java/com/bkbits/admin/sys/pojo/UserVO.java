package com.bkbits.admin.sys.pojo;

import com.easy.query.core.annotation.Navigate;
import com.easy.query.core.enums.RelationTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户输出参数。
 * {@link com.bkbits.dbo.entity.User }
 *
 * @author lkq
 * @easy-query-dto schema: response
 */
@Data
@ApiModel("用户输出参数")
public class UserVO {

    @ApiModelProperty("用户编号")
    private String userId;

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("性别（M=男,F=女,U=未知）")
    private String sex;

    @ApiModelProperty("状态（E=启用,D=禁用）")
    private String status;

    @ApiModelProperty("创建人")
    private String createBy;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("更新人")
    private String updateBy;

    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "最后选择部门id", notes = "保留最后一次登录部门，下次进入系统自动对应部门")
    private String lastDeptId;

    @ApiModelProperty("所属部门列表")
    @Navigate(value = RelationTypeEnum.ManyToMany)
    private List<InternalDept> deptList;

    @ApiModelProperty("用户角色列表")
    @Navigate(value = RelationTypeEnum.ManyToMany)
    private List<InternalRole> roleList;


    /**
     * {@link com.bkbits.dbo.entity.Dept}
     **/
    @Data
    public static class InternalDept {
        @ApiModelProperty("部门编号")
        private String deptId;
        @ApiModelProperty(value = "父级部门编号", notes = "为空表示顶级部门")
        private String parentId;
        @ApiModelProperty("部门名称")
        private String name;
        @ApiModelProperty(value = "状态", notes = "E=启用,D=禁用")
        private String status;
    }


    /**
     * {@link com.bkbits.dbo.entity.Role}
     **/
    @Data
    public static class InternalRole {
        @ApiModelProperty("主键id")
        private String id;
        @ApiModelProperty("角色代码")
        private String code;
        @ApiModelProperty("角色名")
        private String name;
        @ApiModelProperty("排序")
        private Integer sort;
        @ApiModelProperty(value = "状态", notes = "E=启用,D=禁用")
        private String status;
    }
}