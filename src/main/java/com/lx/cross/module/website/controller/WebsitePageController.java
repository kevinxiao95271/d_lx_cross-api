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

@Api(tags = "网站页面")
@RestController
@RequestMapping("/api/website/page")
@RequiredArgsConstructor
@RequirePermission
public class WebsitePageController {
    private final WebsitePageMapper pageMapper;

    @GetMapping("/list") public Result<?> list(@RequestParam Long siteId) { return Result.ok(pageMapper.selectList(new LambdaQueryWrapper<WebsitePage>().eq(WebsitePage::getSiteId, siteId).orderByAsc(WebsitePage::getSort))); }

    @GetMapping("/page") public Result<PageResult<WebsitePage>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam Long siteId) {
        Page<WebsitePage> p = pageMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<WebsitePage>().eq(WebsitePage::getSiteId, siteId).orderByAsc(WebsitePage::getSort));
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<WebsitePage> getById(@PathVariable Long id) { return Result.ok(pageMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody WebsitePage wp) { pageMapper.insert(wp); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody WebsitePage wp) { wp.setId(id); pageMapper.updateById(wp); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { pageMapper.deleteById(id); return Result.ok(); }
}
