package com.lx.cross.module.website.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("website_site")
public class WebsiteSite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String siteName;
    private String domain;
    private Long themeId;
    private Integer status;
    private LocalDateTime publishTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
