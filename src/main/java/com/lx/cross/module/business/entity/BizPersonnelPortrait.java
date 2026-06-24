package com.lx.cross.module.business.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("biz_personnel_portrait")
public class BizPersonnelPortrait {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long personnelId;
    private BigDecimal performanceRate;
    private BigDecimal totalAmount;
    private BigDecimal efficiency;
    private BigDecimal satisfaction;
    private String extraMetrics;
    private String statMonth;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
