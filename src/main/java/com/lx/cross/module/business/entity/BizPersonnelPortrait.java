package com.lx.cross.module.business.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("人员画像")
@TableName("biz_personnel_portrait")
public class BizPersonnelPortrait {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("人员ID")
    private Long personnelId;
    @ApiModelProperty("完成率")
    private BigDecimal performanceRate;
    @ApiModelProperty("总金额")
    private BigDecimal totalAmount;
    @ApiModelProperty("效率")
    private BigDecimal efficiency;
    @ApiModelProperty("满意度")
    private BigDecimal satisfaction;
    @ApiModelProperty("扩展指标")
    private String extraMetrics;
    @ApiModelProperty("统计月份")
    private String statMonth;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
