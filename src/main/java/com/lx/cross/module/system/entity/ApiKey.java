package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("API密钥")
@TableName("api_key")
public class ApiKey {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("platform")
    private String platform;
    @ApiModelProperty("appKey")
    private String appKey;
    @ApiModelProperty("appSecret")
    private String appSecret;
    @ApiModelProperty("keyName")
    private String keyName;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("过期时间")
    private LocalDateTime expireTime;
    @ApiModelProperty("callCount")
    private Long callCount;
    @ApiModelProperty("lastCallTime")
    private LocalDateTime lastCallTime;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
