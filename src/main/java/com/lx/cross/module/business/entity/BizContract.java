package com.lx.cross.module.business.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ApiModel("合同信息")
@TableName("biz_contract")
public class BizContract {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("合同编号")
    private String contractNo;
    @ApiModelProperty("合同名称")
    private String contractName;
    @ApiModelProperty("合同类型")
    private String contractType;
    @ApiModelProperty("甲方")
    private String partyA;
    @ApiModelProperty("乙方")
    private String partyB;
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    @ApiModelProperty("金额")
    private BigDecimal amount;
    @ApiModelProperty("签订日期")
    private LocalDate signDate;
    @ApiModelProperty("开始日期")
    private LocalDate startDate;
    @ApiModelProperty("结束日期")
    private LocalDate endDate;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("审批级别")
    private Integer approvalLevel;
    @ApiModelProperty("当前级别")
    private Integer currentLevel;
    @ApiModelProperty("内容")
    private String content;
    @ApiModelProperty("attachmentIds")
    private String attachmentIds;
    @ApiModelProperty("创建人")
    private Long createBy;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;
}
