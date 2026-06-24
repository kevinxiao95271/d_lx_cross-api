package com.lx.cross.module.website.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("website_theme")
public class WebsiteTheme {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String themeName;
    private String industry;
    private String style;
    private String colorScheme;
    private String thumbnail;
    private String description;
    private String configJson;
    private Integer isPreset;
    private Integer status;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
