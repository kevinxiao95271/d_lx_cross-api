package com.lx.cross.module.video.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("转码记录")
@TableName("video_transcode_record")
public class VideoTranscodeRecord {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("videoId")
    private Long videoId;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("targetFormat")
    private String targetFormat;
    @ApiModelProperty("targetResolution")
    private String targetResolution;
    @ApiModelProperty("targetBitrate")
    private String targetBitrate;
    @ApiModelProperty("outputPath")
    private String outputPath;
    @ApiModelProperty("outputSize")
    private Long outputSize;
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
    @ApiModelProperty("finishTime")
    private LocalDateTime finishTime;
}
