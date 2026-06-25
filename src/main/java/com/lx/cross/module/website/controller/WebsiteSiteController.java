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

@Api(tags = "网站站点")
@RestController
@RequestMapping("/api/website/site")
@RequiredArgsConstructor
@RequirePermission
public class WebsiteSiteController {
    private final WebsiteSiteMapper siteMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<WebsiteSite>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<WebsiteSite> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(WebsiteSite::getUserId, userId);
        qw.orderByDesc(WebsiteSite::getId);
        Page<WebsiteSite> p = siteMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<WebsiteSite> getById(@PathVariable Long id) { return Result.ok(siteMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody WebsiteSite s) { siteMapper.insert(s); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody WebsiteSite s) { s.setId(id); siteMapper.updateById(s); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { siteMapper.deleteById(id); return Result.ok(); }
}
