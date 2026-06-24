package com.lx.cross.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("api_call_log")
public class ApiCallLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long apiKeyId;
    private Long userId;
    private String platform;
    private String apiPath;
    private String requestParam;
    private Integer responseCode;
    private Long costTime;
    private String ip;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
