package com.lx.cross.module.ocr.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("OCR识别结果")
@TableName("ocr_result")
public class OcrResult {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("任务ID")
    private Long taskId;
    @ApiModelProperty("字段名")
    private String fieldName;
    @ApiModelProperty("字段标签")
    private String fieldLabel;
    @ApiModelProperty("字段值")
    private String fieldValue;
    @ApiModelProperty("置信度")
    private Double confidence;
    @ApiModelProperty("位置X")
    private Integer positionX;
    @ApiModelProperty("位置Y")
    private Integer positionY;
    @ApiModelProperty("宽度")
    private Integer positionW;
    @ApiModelProperty("高度")
    private Integer positionH;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
