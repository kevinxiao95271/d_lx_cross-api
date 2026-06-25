package com.lx.cross.module.system.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("系统菜单")
@TableName("sys_menu")
public class SysMenu {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("父级ID")
    private Long parentId;
    @ApiModelProperty("menuName")
    private String menuName;
    @ApiModelProperty("menuType")
    private String menuType;
    @ApiModelProperty("路径")
    private String path;
    @ApiModelProperty("component")
    private String component;
    @ApiModelProperty("权限标识")
    private String perms;
    @ApiModelProperty("图标")
    private String icon;
    @ApiModelProperty("排序")
    private Integer sort;
    @ApiModelProperty("是否可见")
    private Integer visible;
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
