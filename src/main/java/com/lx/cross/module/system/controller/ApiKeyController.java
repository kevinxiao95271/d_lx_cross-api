package com.lx.cross.module.system.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "API密钥")
@RestController
@RequestMapping("/api/key")
@RequiredArgsConstructor
@RequirePermission
public class ApiKeyController {
    private final ApiKeyMapper apiKeyMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<ApiKey>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<ApiKey> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(ApiKey::getUserId, userId);
        qw.orderByDesc(ApiKey::getId);
        Page<ApiKey> p = apiKeyMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping
    public Result<ApiKey> create(@RequestBody ApiKey key) {
        key.setAppKey("lx-" + IdUtil.fastSimpleUUID().substring(0, 16));
        key.setAppSecret(IdUtil.fastSimpleUUID());
        key.setStatus(1);
        apiKeyMapper.insert(key);
        return Result.ok(key);
    }

    @ApiOperation("查询")
    @PutMapping("/{id}/toggle")
    public Result<Void> toggle(@PathVariable Long id) {
        ApiKey key = apiKeyMapper.selectById(id);
        key.setStatus(key.getStatus() == 1 ? 0 : 1);
        apiKeyMapper.updateById(key);
        return Result.ok();
    }

    @ApiOperation("查询")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        apiKeyMapper.deleteById(id);
        return Result.ok();
    }
}
