package com.lx.cross.module.website.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@ApiModel("网站页面")
@TableName("website_page")
public class WebsitePage {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("站点ID")
    private Long siteId;
    @ApiModelProperty("父级ID")
    private Long parentId;
    @ApiModelProperty("页面名称")
    private String pageName;
    @ApiModelProperty("slug")
    private String slug;
    @ApiModelProperty("contentJson")
    private String contentJson;
    @ApiModelProperty("排序")
    private Integer sort;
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
