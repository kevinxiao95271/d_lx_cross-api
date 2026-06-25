package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.lx.cross.common.Phone;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("系统用户")
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 30, message = "用户名2-30位")
    @ApiModelProperty("用户名")
    private String username;
    @Size(min = 6, max = 100, message = "密码至少6位")
    @ApiModelProperty("密码")
    private String password;
    @Phone(message = "手机号格式不正确")
    @Size(max = 20, message = "手机号最长20位")
    @ApiModelProperty("手机号")
    private String phone;
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱最长100字符")
    @ApiModelProperty("邮箱")
    private String email;
    @ApiModelProperty("真实姓名")
    private String realName;
    @ApiModelProperty("昵称")
    private String nickname;
    @ApiModelProperty("头像")
    private String avatar;
    @ApiModelProperty("性别")
    private Integer gender;
    @ApiModelProperty("userType")
    private String userType;
    @ApiModelProperty("enterpriseName")
    private String enterpriseName;
    @ApiModelProperty("businessLicense")
    private String businessLicense;
    @ApiModelProperty("idCard")
    private String idCard;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("loginErrors")
    private Integer loginErrors;
    @ApiModelProperty("lockedUntil")
    private LocalDateTime lockedUntil;
    @ApiModelProperty("lastLoginIp")
    private String lastLoginIp;
    @ApiModelProperty("lastLoginTime")
    private LocalDateTime lastLoginTime;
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
