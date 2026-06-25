package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@ApiModel("用户角色关联")
@TableName("sys_user_role")
public class SysUserRole {
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("角色ID")
    private Long roleId;
}
