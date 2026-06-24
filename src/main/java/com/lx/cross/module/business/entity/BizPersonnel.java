package com.lx.cross.module.business.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_personnel")
public class BizPersonnel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private String employeeNo;
    private String department;
    private String position;
    private String phone;
    private String email;
    private LocalDate joinDate;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
