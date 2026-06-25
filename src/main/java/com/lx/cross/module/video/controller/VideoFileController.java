package com.lx.cross.module.video.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.video.entity.*;
import com.lx.cross.module.video.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "视频文件")
@RestController
@RequestMapping("/api/video/file")
@RequiredArgsConstructor
@RequirePermission
public class VideoFileController {
    private final VideoFileMapper videoFileMapper;
    private final VideoTranscodeRecordMapper transcodeMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<VideoFile>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId, @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<VideoFile> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(VideoFile::getUserId, userId);
        if (status != null) qw.eq(VideoFile::getStatus, status);
        qw.orderByDesc(VideoFile::getId);
        Page<VideoFile> p = videoFileMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<VideoFile> getById(@PathVariable Long id) { return Result.ok(videoFileMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody VideoFile vf) { videoFileMapper.insert(vf); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody VideoFile vf) { vf.setId(id); videoFileMapper.updateById(vf); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { videoFileMapper.deleteById(id); return Result.ok(); }

    @GetMapping("/transcode/page") public Result<PageResult<VideoTranscodeRecord>> transcodePage(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long videoId) {
        LambdaQueryWrapper<VideoTranscodeRecord> qw = new LambdaQueryWrapper<>();
        if (videoId != null) qw.eq(VideoTranscodeRecord::getVideoId, videoId);
        qw.orderByDesc(VideoTranscodeRecord::getId);
        Page<VideoTranscodeRecord> p = transcodeMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }
    @PostMapping("/transcode") public Result<Void> addTranscode(@RequestBody VideoTranscodeRecord tr) { transcodeMapper.insert(tr); return Result.ok(); }
}
