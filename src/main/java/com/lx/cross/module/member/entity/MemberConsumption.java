package com.lx.cross.module.member.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_consumption")
public class MemberConsumption {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long packageId;
    private BigDecimal amount;
    private String paymentMethod;
    private String tradeNo;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
