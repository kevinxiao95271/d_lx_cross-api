package com.lx.cross.module.business.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.business.entity.*;
import com.lx.cross.module.business.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "人员管理")
@RestController
@RequestMapping("/api/biz/personnel")
@RequiredArgsConstructor
@RequirePermission
public class BizPersonnelController {
    private final BizPersonnelMapper personnelMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<BizPersonnel>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId, @RequestParam(required = false) String department) {
        LambdaQueryWrapper<BizPersonnel> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(BizPersonnel::getUserId, userId);
        if (department != null) qw.eq(BizPersonnel::getDepartment, department);
        qw.orderByDesc(BizPersonnel::getId);
        Page<BizPersonnel> p = personnelMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<BizPersonnel> getById(@PathVariable Long id) { return Result.ok(personnelMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody BizPersonnel bp) { personnelMapper.insert(bp); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody BizPersonnel bp) { bp.setId(id); personnelMapper.updateById(bp); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { personnelMapper.deleteById(id); return Result.ok(); }
}
