package com.lx.cross.module.code.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.code.entity.*;
import com.lx.cross.module.code.service.CodeFileService;
import com.lx.cross.module.code.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "代码文件")
@RestController
@RequestMapping("/api/code/file")
@RequiredArgsConstructor
@RequirePermission
public class CodeFileController {
    private final CodeFileMapper codeFileMapper;
    private final CodeFileService codeFileService;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<CodeFile>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId, @RequestParam(required = false) Integer encryptStatus) {
        LambdaQueryWrapper<CodeFile> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(CodeFile::getUserId, userId);
        if (encryptStatus != null) qw.eq(CodeFile::getEncryptStatus, encryptStatus);
        qw.orderByDesc(CodeFile::getId);
        Page<CodeFile> p = codeFileMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @ApiOperation("查询")
    @GetMapping("/{id}")
    public Result<CodeFile> getById(@PathVariable Long id) {
        CodeFile cf = codeFileMapper.selectById(id);
        // 已加密且未过期才返回下载密钥
        if (cf != null && cf.getEncryptStatus() == 2) {
            cf.setOriginalPath(null); // 加密后隐藏原始路径
        }
        return Result.ok(cf);
    }

    @PostMapping
    public Result<Void> add(@RequestBody CodeFile cf) {
        codeFileMapper.insert(cf);
        return Result.ok();
    }

    @ApiOperation("查询")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CodeFile cf) {
        cf.setId(id);
        codeFileMapper.updateById(cf);
        return Result.ok();
    }

    @ApiOperation("查询")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        codeFileMapper.deleteById(id);
        return Result.ok();
    }

    /**
     * 触发AES-256加密（异步执行）
     */
    @ApiOperation("查询")
    @PostMapping("/{id}/encrypt")
    public Result<String> encrypt(@PathVariable Long id) {
        CodeFile cf = codeFileMapper.selectById(id);
        if (cf == null) return Result.fail("文件不存在");
        if (cf.getEncryptStatus() != 0) return Result.fail("状态不满足，当前状态：" + cf.getEncryptStatus());
        codeFileService.encryptAsync(id);
        return Result.ok("加密任务已提交，可通过查询接口追踪进度");
    }
}
