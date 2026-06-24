package com.lx.cross.module.code.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("code_file")
public class CodeFile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String fileName;
    private Long fileSize;
    private String phpVersion;
    private String originalPath;
    private String encryptedPath;
    private Integer encryptStatus;
    private String encryptAlg;
    private LocalDateTime encryptTime;
    private String downloadKey;
    private LocalDateTime downloadExpire;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
