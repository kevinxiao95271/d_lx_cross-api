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

@Api(tags = "证照记录")
@RestController
@RequestMapping("/api/cert/record")
@RequiredArgsConstructor
@RequirePermission
public class CertRecordController {
    private final CertRecordMapper certRecordMapper;
    private final CertAttachmentMapper attachmentMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<CertRecord>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId, @RequestParam(required = false) Long certTypeId) {
        LambdaQueryWrapper<CertRecord> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(CertRecord::getUserId, userId);
        if (certTypeId != null) qw.eq(CertRecord::getCertTypeId, certTypeId);
        qw.orderByDesc(CertRecord::getId);
        Page<CertRecord> p = certRecordMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<CertRecord> getById(@PathVariable Long id) { return Result.ok(certRecordMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody CertRecord cr) { certRecordMapper.insert(cr); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody CertRecord cr) { cr.setId(id); certRecordMapper.updateById(cr); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { certRecordMapper.deleteById(id); return Result.ok(); }

    @GetMapping("/attachment/list") public Result<?> attachments(@RequestParam Long certId) { return Result.ok(attachmentMapper.selectList(new LambdaQueryWrapper<CertAttachment>().eq(CertAttachment::getCertId, certId))); }
    @PostMapping("/attachment") public Result<Void> addAttachment(@RequestBody CertAttachment ca) { attachmentMapper.insert(ca); return Result.ok(); }
    @DeleteMapping("/attachment/{id}") public Result<Void> deleteAttachment(@PathVariable Long id) { attachmentMapper.deleteById(id); return Result.ok(); }
}
