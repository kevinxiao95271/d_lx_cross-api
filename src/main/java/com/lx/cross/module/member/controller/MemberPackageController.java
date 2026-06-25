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

@Api(tags = "会员套餐")
@RestController
@RequestMapping("/api/member/package")
@RequiredArgsConstructor
@RequirePermission
public class MemberPackageController {
    private final MemberPackageMapper packageMapper;

    @ApiOperation("查询")
    @GetMapping("/list")
    public Result<?> list() {
        return Result.ok(packageMapper.selectList(new LambdaQueryWrapper<MemberPackage>().eq(MemberPackage::getStatus, 1).orderByAsc(MemberPackage::getSort)));
    }

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<MemberPackage>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Page<MemberPackage> p = packageMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<MemberPackage>().orderByAsc(MemberPackage::getSort));
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping public Result<Void> add(@RequestBody MemberPackage pkg) { packageMapper.insert(pkg); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody MemberPackage pkg) { pkg.setId(id); packageMapper.updateById(pkg); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { packageMapper.deleteById(id); return Result.ok(); }
}
