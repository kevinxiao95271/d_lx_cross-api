package com.lx.cross.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String phone;
    private String email;
    private String realName;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String userType;
    private String enterpriseName;
    private String businessLicense;
    private String idCard;
    private Integer status;
    private Integer loginErrors;
    private LocalDateTime lockedUntil;
    private String lastLoginIp;
    private LocalDateTime lastLoginTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
