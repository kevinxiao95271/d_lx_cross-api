package com.lx.cross.module.cert.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ApiModel("证照记录")
@TableName("cert_record")
public class CertRecord {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("certTypeId")
    private Long certTypeId;
    @ApiModelProperty("证照名称")
    private String certName;
    @ApiModelProperty("证照编号")
    private String certNo;
    @ApiModelProperty("持有人姓名")
    private String holderName;
    @ApiModelProperty("issueAuthority")
    private String issueAuthority;
    @ApiModelProperty("签发日期")
    private LocalDate issueDate;
    @ApiModelProperty("expireDate")
    private LocalDate expireDate;
    @ApiModelProperty("fieldsJson")
    private String fieldsJson;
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
