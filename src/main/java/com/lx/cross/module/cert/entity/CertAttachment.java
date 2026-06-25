package com.lx.cross.module.cert.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("证照附件")
@TableName("cert_attachment")
public class CertAttachment {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("certId")
    private Long certId;
    @ApiModelProperty("文件ID")
    private Long fileId;
    @ApiModelProperty("attachType")
    private String attachType;
    @ApiModelProperty("background")
    private String background;
    @ApiModelProperty("photoSize")
    private String photoSize;
    @ApiModelProperty("排序")
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
