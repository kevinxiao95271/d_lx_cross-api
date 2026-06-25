package com.lx.cross.module.member.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@ApiModel("会员套餐")
@TableName("member_package")
public class MemberPackage {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("套餐名称")
    private String packageName;
    @ApiModelProperty("套餐级别")
    private String packageLevel;
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    @ApiModelProperty("价格")
    private BigDecimal price;
    @ApiModelProperty("有效天数")
    private Integer durationDays;
    @ApiModelProperty("存储限制")
    private Long storageLimit;
    @ApiModelProperty("最大用户数")
    private Integer maxUsers;
    @ApiModelProperty("permissions")
    private String permissions;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("排序")
    private Integer sort;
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
