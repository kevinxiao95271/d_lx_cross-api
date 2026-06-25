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

@Api(tags = "网站主题")
@RestController
@RequestMapping("/api/website/theme")
@RequiredArgsConstructor
@RequirePermission
public class WebsiteThemeController {
    private final WebsiteThemeMapper themeMapper;

    @GetMapping("/list") public Result<?> list(@RequestParam(required = false) String industry, @RequestParam(required = false) String style) {
        LambdaQueryWrapper<WebsiteTheme> qw = new LambdaQueryWrapper<>();
        if (industry != null) qw.eq(WebsiteTheme::getIndustry, industry);
        if (style != null) qw.eq(WebsiteTheme::getStyle, style);
        qw.eq(WebsiteTheme::getStatus, 1).orderByAsc(WebsiteTheme::getSort);
        return Result.ok(themeMapper.selectList(qw));
    }

    @GetMapping("/page") public Result<PageResult<WebsiteTheme>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Page<WebsiteTheme> p = themeMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<WebsiteTheme>().orderByAsc(WebsiteTheme::getSort));
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<WebsiteTheme> getById(@PathVariable Long id) { return Result.ok(themeMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody WebsiteTheme t) { themeMapper.insert(t); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody WebsiteTheme t) { t.setId(id); themeMapper.updateById(t); return Result.ok(); }
}
