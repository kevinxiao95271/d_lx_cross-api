package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@ApiModel("角色菜单关联")
@TableName("sys_role_menu")
public class SysRoleMenu {
    @ApiModelProperty("角色ID")
    private Long roleId;
    @ApiModelProperty("菜单ID")
    private Long menuId;
}
