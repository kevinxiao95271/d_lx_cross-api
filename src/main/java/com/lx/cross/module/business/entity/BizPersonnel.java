package com.lx.cross.module.business.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.lx.cross.common.Phone;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ApiModel("人员信息")
@TableName("biz_personnel")
public class BizPersonnel {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称最长100字符")
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("工号")
    private String employeeNo;
    @ApiModelProperty("部门")
    private String department;
    @ApiModelProperty("职位")
    private String position;
    @Phone(message = "手机号格式不正确")
    @Size(max = 20, message = "手机号最长20位")
    @ApiModelProperty("手机号")
    private String phone;
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱最长100字符")
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty("入职日期")
    private LocalDate joinDate;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;
}
