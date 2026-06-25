package com.lx.cross.module.member.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.member.entity.*;
import com.lx.cross.module.member.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "消费记录")
@RestController
@RequestMapping("/api/member/consumption")
@RequiredArgsConstructor
@RequirePermission
public class MemberConsumptionController {
    private final MemberConsumptionMapper consumptionMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<MemberConsumption>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<MemberConsumption> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(MemberConsumption::getUserId, userId);
        qw.orderByDesc(MemberConsumption::getId);
        Page<MemberConsumption> p = consumptionMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping public Result<Void> add(@RequestBody MemberConsumption mc) { consumptionMapper.insert(mc); return Result.ok(); }
}
