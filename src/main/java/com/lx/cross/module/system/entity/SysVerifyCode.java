package com.lx.cross.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_verify_code")
public class SysVerifyCode {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String target;
    private String code;
    private String type;
    private String channel;
    private Integer used;
    private LocalDateTime expireTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
