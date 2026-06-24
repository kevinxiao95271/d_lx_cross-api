package com.lx.cross.module.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_member")
public class UserMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long packageId;
    private LocalDateTime startTime;
    private LocalDateTime expireTime;
    private Integer status;
    private Integer autoRenew;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
