package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("操作日志")
@TableName("sys_oper_log")
public class SysOperLog {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 30, message = "用户名2-30位")
    @ApiModelProperty("用户名")
    private String username;
    @ApiModelProperty("模块")
    private String module;
    @ApiModelProperty("操作")
    private String action;
    @ApiModelProperty("target")
    private String target;
    @ApiModelProperty("targetId")
    private Long targetId;
    @ApiModelProperty("请求方法")
    private String requestMethod;
    @ApiModelProperty("请求URL")
    private String requestUrl;
    @ApiModelProperty("requestParam")
    private String requestParam;
    @ApiModelProperty("result")
    private String result;
    @ApiModelProperty("耗时")
    private Long costTime;
    @ApiModelProperty("IP地址")
    private String ip;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
