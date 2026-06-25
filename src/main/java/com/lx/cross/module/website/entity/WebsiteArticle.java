package com.lx.cross.module.website.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("网站文章")
@TableName("website_article")
public class WebsiteArticle {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("站点ID")
    private Long siteId;
    @ApiModelProperty("标题")
    private String title;
    @ApiModelProperty("摘要")
    private String summary;
    @ApiModelProperty("内容")
    private String content;
    @ApiModelProperty("coverImage")
    private String coverImage;
    @ApiModelProperty("分类")
    private String category;
    @ApiModelProperty("tags")
    private String tags;
    @Min(value = 0, message = "状态值无效")
    @Max(value = 9, message = "状态值无效")
    @ApiModelProperty("状态")
    private Integer status;
    @ApiModelProperty("viewCount")
    private Integer viewCount;
    @ApiModelProperty("发布时间")
    private LocalDateTime publishTime;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
