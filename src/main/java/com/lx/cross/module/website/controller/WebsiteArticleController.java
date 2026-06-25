package com.lx.cross.module.website.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.website.entity.*;
import com.lx.cross.module.website.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "网站文章")
@RestController
@RequestMapping("/api/website/article")
@RequiredArgsConstructor
@RequirePermission
public class WebsiteArticleController {
    private final WebsiteArticleMapper articleMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<WebsiteArticle>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long siteId, @RequestParam(required = false) String category) {
        LambdaQueryWrapper<WebsiteArticle> qw = new LambdaQueryWrapper<>();
        if (siteId != null) qw.eq(WebsiteArticle::getSiteId, siteId);
        if (category != null) qw.eq(WebsiteArticle::getCategory, category);
        qw.orderByDesc(WebsiteArticle::getId);
        Page<WebsiteArticle> p = articleMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<WebsiteArticle> getById(@PathVariable Long id) { return Result.ok(articleMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody WebsiteArticle a) { articleMapper.insert(a); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody WebsiteArticle a) { a.setId(id); articleMapper.updateById(a); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { articleMapper.deleteById(id); return Result.ok(); }
}
