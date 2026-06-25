package com.lx.cross.module.ocr.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("OCR识别任务")
@TableName("ocr_task")
public class OcrTask {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("文件URL")
    private String fileUrl;
    @ApiModelProperty("OCR类型")
    private String ocrType;
    @ApiModelProperty("原始文本")
    private String originalText;
    @ApiModelProperty("解析JSON")
    private String parsedJson;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("失败原因")
    private String failReason;
    @ApiModelProperty("耗时")
    private Long costTime;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
