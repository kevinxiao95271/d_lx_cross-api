package com.lx.cross.module.website.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("网站主题")
@TableName("website_theme")
public class WebsiteTheme {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("主题名")
    private String themeName;
    @ApiModelProperty("industry")
    private String industry;
    @ApiModelProperty("style")
    private String style;
    @ApiModelProperty("colorScheme")
    private String colorScheme;
    @ApiModelProperty("thumbnail")
    private String thumbnail;
    @ApiModelProperty("描述")
    private String description;
    @ApiModelProperty("configJson")
    private String configJson;
    @ApiModelProperty("isPreset")
    private Integer isPreset;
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
}
