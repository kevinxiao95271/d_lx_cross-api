package com.lx.cross.module.system.controller;

import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sys/log")
@RequiredArgsConstructor
@RequirePermission
public class SysLogController {

    private final SysLoginLogMapper loginLogMapper;
    private final SysOperLogMapper operLogMapper;

    @GetMapping("/login/page")
    public Result<PageResult<SysLoginLog>> loginPage(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(required = false) Long userId,
                                                      @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<SysLoginLog> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(SysLoginLog::getUserId, userId);
        if (status != null) qw.eq(SysLoginLog::getStatus, status);
        qw.orderByDesc(SysLoginLog::getId);
        Page<SysLoginLog> p = loginLogMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/oper/page")
    public Result<PageResult<SysOperLog>> operPage(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(required = false) Long userId,
                                                    @RequestParam(required = false) String module) {
        LambdaQueryWrapper<SysOperLog> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(SysOperLog::getUserId, userId);
        if (module != null) qw.eq(SysOperLog::getModule, module);
        qw.orderByDesc(SysOperLog::getId);
        Page<SysOperLog> p = operLogMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }
}
