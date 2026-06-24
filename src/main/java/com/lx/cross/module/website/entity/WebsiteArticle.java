package com.lx.cross.module.website.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("website_article")
public class WebsiteArticle {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long siteId;
    private String title;
    private String summary;
    private String content;
    private String coverImage;
    private String category;
    private String tags;
    private Integer status;
    private Integer viewCount;
    private LocalDateTime publishTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
