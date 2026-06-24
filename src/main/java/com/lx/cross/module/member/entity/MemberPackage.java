package com.lx.cross.module.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_package")
public class MemberPackage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String packageName;
    private String packageLevel;
    private BigDecimal price;
    private Integer durationDays;
    private Long storageLimit;
    private Integer maxUsers;
    private String permissions;
    private Integer status;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
