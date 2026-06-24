package com.lx.cross.module.cert.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("cert_record")
public class CertRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long certTypeId;
    private String certName;
    private String certNo;
    private String holderName;
    private String issueAuthority;
    private LocalDate issueDate;
    private LocalDate expireDate;
    private String fieldsJson;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
