package com.lx.cross.module.member.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("消费记录")
@TableName("member_consumption")
public class MemberConsumption {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("套餐ID")
    private Long packageId;
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    @ApiModelProperty("金额")
    private BigDecimal amount;
    @ApiModelProperty("支付方式")
    private String paymentMethod;
    @ApiModelProperty("交易号")
    private String tradeNo;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
