package com.lx.cross.module.website.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("website_page")
public class WebsitePage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long siteId;
    private Long parentId;
    private String pageName;
    private String slug;
    private String contentJson;
    private Integer sort;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
