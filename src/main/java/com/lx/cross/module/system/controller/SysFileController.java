package com.lx.cross.module.system.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.common.UserContext;
import com.lx.cross.module.system.entity.SysFile;
import com.lx.cross.module.system.service.SysFileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Api(tags = "文件管理")
@RestController
@RequestMapping("/api/sys/file")
@RequiredArgsConstructor
@RequirePermission
public class SysFileController {

    private final SysFileService fileService;

    /** userId优先取参数，未传则从Token自动获取 */
    private Long resolveUserId(Long paramUserId) {
        return paramUserId != null ? paramUserId : UserContext.getUserId();
    }

    @ApiOperation("查询")
    @PostMapping("/upload")
    public Result<SysFile> upload(@RequestParam MultipartFile file,
                                   @RequestParam(required = false) Long userId,
                                   @RequestParam(defaultValue = "COMMON") String platform) {
        return Result.ok(fileService.upload(file, resolveUserId(userId), platform));
    }

    /** MD5秒传检查 */
    @ApiOperation("查询")
    @PostMapping("/upload/check")
    public Result<Map<String, Object>> check(@RequestParam String md5,
                                              @RequestParam(required = false) Long userId) {
        return Result.ok(fileService.checkMd5(md5, resolveUserId(userId)));
    }

    /** 上传分片 */
    @ApiOperation("查询")
    @PostMapping("/upload/chunk")
    public Result<Void> uploadChunk(@RequestParam String uploadId,
                                     @RequestParam int chunkIndex,
                                     @RequestParam int totalChunks,
                                     @RequestParam MultipartFile chunk) {
        fileService.uploadChunk(uploadId, chunkIndex, totalChunks, chunk);
        return Result.ok();
    }

    /** 合并分片 */
    @ApiOperation("查询")
    @PostMapping("/upload/merge")
    public Result<SysFile> merge(@RequestParam String uploadId,
                                  @RequestParam String fileName,
                                  @RequestParam(required = false) Long userId,
                                  @RequestParam(defaultValue = "COMMON") String platform,
                                  @RequestParam(defaultValue = "") String md5) {
        return Result.ok(fileService.mergeChunks(uploadId, fileName, resolveUserId(userId), platform, md5));
    }

    @ApiOperation("查询")
    @GetMapping("/download/{id}")
    public byte[] download(@PathVariable Long id) {
        return fileService.download(id);
    }

    @ApiOperation("查询")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.ok();
    }

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<SysFile>> page(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) Long userId,
                                             @RequestParam(required = false) String fileType,
                                             @RequestParam(required = false) String platform) {
        LambdaQueryWrapper<SysFile> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(SysFile::getUserId, userId);
        if (fileType != null) qw.eq(SysFile::getFileType, fileType);
        if (platform != null) qw.eq(SysFile::getPlatform, platform);
        qw.orderByDesc(SysFile::getId);
        Page<SysFile> p = fileService.page(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @ApiOperation("查询")
    @GetMapping("/{id}")
    public Result<SysFile> getById(@PathVariable Long id) {
        return Result.ok(fileService.getById(id));
    }
}
