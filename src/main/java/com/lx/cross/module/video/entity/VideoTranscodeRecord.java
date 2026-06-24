package com.lx.cross.module.video.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("video_transcode_record")
public class VideoTranscodeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long videoId;
    private Long userId;
    private String targetFormat;
    private String targetResolution;
    private String targetBitrate;
    private String outputPath;
    private Long outputSize;
    private Integer status;
    private String failReason;
    private Long costTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime finishTime;
}
