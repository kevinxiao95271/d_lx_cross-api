package com.lx.cross.module.business.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("合同审批记录")
@TableName("biz_contract_approval")
public class BizContractApproval {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("合同ID")
    private Long contractId;
    @ApiModelProperty("审批级别")
    private Integer approvalLevel;
    @ApiModelProperty("approverId")
    private Long approverId;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("comment")
    private String comment;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @ApiModelProperty("handleTime")
    private LocalDateTime handleTime;
}
