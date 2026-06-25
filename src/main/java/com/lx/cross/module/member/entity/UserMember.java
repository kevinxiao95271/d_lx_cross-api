package com.lx.cross.module.member.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("用户会员")
@TableName("user_member")
public class UserMember {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("套餐ID")
    private Long packageId;
    @ApiModelProperty("startTime")
    private LocalDateTime startTime;
    @ApiModelProperty("过期时间")
    private LocalDateTime expireTime;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("自动续费")
    private Integer autoRenew;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
