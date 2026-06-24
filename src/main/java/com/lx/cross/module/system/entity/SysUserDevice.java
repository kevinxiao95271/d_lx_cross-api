package com.lx.cross.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user_device")
public class SysUserDevice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String deviceInfo;
    private String ip;
    private LocalDateTime loginTime;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
