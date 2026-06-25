package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("API调用日志")
@TableName("api_call_log")
public class ApiCallLog {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("apiKeyId")
    private Long apiKeyId;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("platform")
    private String platform;
    @ApiModelProperty("apiPath")
    private String apiPath;
    @ApiModelProperty("requestParam")
    private String requestParam;
    @ApiModelProperty("responseCode")
    private Integer responseCode;
    @ApiModelProperty("耗时")
    private Long costTime;
    @ApiModelProperty("IP地址")
    private String ip;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
