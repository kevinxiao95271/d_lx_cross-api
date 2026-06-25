package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("登录日志")
@TableName("sys_login_log")
public class SysLoginLog {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 30, message = "用户名2-30位")
    @ApiModelProperty("用户名")
    private String username;
    @ApiModelProperty("IP地址")
    private String ip;
    @ApiModelProperty("location")
    private String location;
    @ApiModelProperty("设备")
    private String device;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("失败原因")
    private String failReason;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
