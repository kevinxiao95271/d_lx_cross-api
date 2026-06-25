package com.lx.cross.module.business.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ApiModel("业绩记录")
@TableName("biz_performance")
public class BizPerformance {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("人员ID")
    private Long personnelId;
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    @ApiModelProperty("金额")
    private BigDecimal amount;
    @ApiModelProperty("业绩日期")
    private LocalDate performanceDate;
    @ApiModelProperty("分类")
    private String category;
    @ApiModelProperty("描述")
    private String description;
    @ApiModelProperty("来源")
    private String source;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
