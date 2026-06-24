package com.lx.cross.module.business.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_performance")
public class BizPerformance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long personnelId;
    private BigDecimal amount;
    private LocalDate performanceDate;
    private String category;
    private String description;
    private String source;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
