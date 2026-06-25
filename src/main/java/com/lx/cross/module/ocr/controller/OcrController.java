package com.lx.cross.module.ocr.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lx.cross.common.*;
import com.lx.cross.module.ocr.entity.*;
import com.lx.cross.module.ocr.mapper.*;
import com.lx.cross.module.ocr.service.OcrService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Api(tags = "OCR识别")
@RestController
@RequestMapping("/api/ocr")
@RequiredArgsConstructor
@RequirePermission
public class OcrController {

    private final OcrService ocrService;
    private final OcrTaskMapper taskMapper;
    private final OcrResultMapper resultMapper;

    @ApiOperation("上传图片进行OCR识别")
    @PostMapping("/recognize")
    public Result<Map<String, Object>> recognize(
            @ApiParam("图片文件") @RequestParam("file") MultipartFile file,
            @ApiParam("证件类型: ID_CARD/BizLicense") @RequestParam(defaultValue = "ID_CARD") String ocrType,
            @ApiParam("用户ID") @RequestParam(required = false) Long userId) throws IOException {
        Long uid = userId != null ? userId : UserContext.getUserId();
        byte[] bytes = file.getBytes();

        OcrTask task = new OcrTask();
        task.setUserId(uid);
        task.setOcrType(ocrType);
        task.setFileUrl(file.getOriginalFilename());
        task.setStatus(0);
        taskMapper.insert(task);

        ocrService.recognizeAsync(task.getId(), null, ocrType);
        // 同步也做一次让前端直接拿到结果
        Map<String, Object> result = ocrService.recognizeFromBytes(bytes, ocrType);
        result.put("taskId", task.getId());
        return Result.ok(result);
    }

    @ApiOperation("通过URL进行OCR识别")
    @PostMapping("/recognize/url")
    public Result<Map<String, Object>> recognizeUrl(
            @ApiParam("图片URL") @RequestParam String imageUrl,
            @ApiParam("证件类型") @RequestParam(defaultValue = "ID_CARD") String ocrType,
            @ApiParam("用户ID") @RequestParam(required = false) Long userId) {
        Long uid = userId != null ? userId : UserContext.getUserId();
        Map<String, Object> result = ocrService.recognizeFromUrl(imageUrl, ocrType);
        OcrTask task = new OcrTask();
        task.setUserId(uid);
        task.setFileUrl(imageUrl);
        task.setOcrType(ocrType);
        task.setStatus(1);
        task.setOriginalText((String) result.get("rawText"));
        taskMapper.insert(task);
        result.put("taskId", task.getId());
        return Result.ok(result);
    }

    @ApiOperation("OCR识别任务分页")
    @GetMapping("/task/page")
    public Result<PageResult<OcrTask>> taskPage(
            @ApiParam("页码") @RequestParam(defaultValue = "1") int page,
            @ApiParam("页大小") @RequestParam(defaultValue = "10") int size,
            @ApiParam("用户ID") @RequestParam(required = false) Long userId,
            @ApiParam("OCR类型") @RequestParam(required = false) String ocrType) {
        LambdaQueryWrapper<OcrTask> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(OcrTask::getUserId, userId);
        if (ocrType != null) qw.eq(OcrTask::getOcrType, ocrType);
        qw.orderByDesc(OcrTask::getId);
        Page<OcrTask> p = taskMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @ApiOperation("OCR识别结果查询")
    @GetMapping("/result/{taskId}")
    public Result<List<OcrResult>> results(@ApiParam("任务ID") @PathVariable Long taskId) {
        List<OcrResult> list = resultMapper.selectList(
                new LambdaQueryWrapper<OcrResult>().eq(OcrResult::getTaskId, taskId));
        return Result.ok(list);
    }

    @ApiOperation("OCR任务详情")
    @GetMapping("/task/{id}")
    public Result<OcrTask> taskDetail(@ApiParam("任务ID") @PathVariable Long id) {
        return Result.ok(taskMapper.selectById(id));
    }
}
