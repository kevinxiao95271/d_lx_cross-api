package com.lx.cross.module.cert.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("cert_attachment")
public class CertAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long certId;
    private Long fileId;
    private String attachType;
    private String background;
    private String photoSize;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
