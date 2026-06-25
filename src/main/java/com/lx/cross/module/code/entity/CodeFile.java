package com.lx.cross.module.code.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("代码文件")
@TableName("code_file")
public class CodeFile {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("文件名")
    private String fileName;
    @ApiModelProperty("文件大小")
    private Long fileSize;
    @ApiModelProperty("phpVersion")
    private String phpVersion;
    @ApiModelProperty("originalPath")
    private String originalPath;
    @ApiModelProperty("encryptedPath")
    private String encryptedPath;
    @ApiModelProperty("加密状态")
    private Integer encryptStatus;
    @ApiModelProperty("encryptAlg")
    private String encryptAlg;
    @ApiModelProperty("encryptTime")
    private LocalDateTime encryptTime;
    @ApiModelProperty("downloadKey")
    private String downloadKey;
    @ApiModelProperty("downloadExpire")
    private LocalDateTime downloadExpire;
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
