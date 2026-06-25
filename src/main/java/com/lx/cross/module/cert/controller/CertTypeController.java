package com.lx.cross.module.cert.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.cert.entity.*;
import com.lx.cross.module.cert.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "证照类型")
@RestController
@RequestMapping("/api/cert/type")
@RequiredArgsConstructor
@RequirePermission
public class CertTypeController {
    private final CertTypeMapper certTypeMapper;

    @GetMapping("/list") public Result<?> list() { return Result.ok(certTypeMapper.selectList(new LambdaQueryWrapper<CertType>().eq(CertType::getStatus, 1).orderByAsc(CertType::getSort))); }
    @GetMapping("/page") public Result<PageResult<CertType>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size) {
        Page<CertType> p = certTypeMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<CertType>().orderByAsc(CertType::getSort));
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }
    @PostMapping public Result<Void> add(@RequestBody CertType ct) { certTypeMapper.insert(ct); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody CertType ct) { ct.setId(id); certTypeMapper.updateById(ct); return Result.ok(); }
}
