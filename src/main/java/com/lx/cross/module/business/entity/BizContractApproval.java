package com.lx.cross.module.business.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("biz_contract_approval")
public class BizContractApproval {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long contractId;
    private Integer approvalLevel;
    private Long approverId;
    private Integer status;
    private String comment;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
