package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("验证码")
@TableName("sys_verify_code")
public class SysVerifyCode {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("target")
    private String target;
    @ApiModelProperty("code")
    private String code;
    @ApiModelProperty("类型")
    private String type;
    @ApiModelProperty("channel")
    private String channel;
    @ApiModelProperty("used")
    private Integer used;
    @ApiModelProperty("过期时间")
    private LocalDateTime expireTime;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
