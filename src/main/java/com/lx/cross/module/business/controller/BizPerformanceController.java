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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Api(tags = "业绩管理")
@RestController
@RequestMapping("/api/biz/performance")
@RequiredArgsConstructor
@RequirePermission
public class BizPerformanceController {
    private final BizPerformanceMapper performanceMapper;
    private final BizPersonnelPortraitMapper portraitMapper;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<BizPerformance>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId, @RequestParam(required = false) Long personnelId) {
        LambdaQueryWrapper<BizPerformance> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(BizPerformance::getUserId, userId);
        if (personnelId != null) qw.eq(BizPerformance::getPersonnelId, personnelId);
        qw.orderByDesc(BizPerformance::getPerformanceDate);
        Page<BizPerformance> p = performanceMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<BizPerformance> getById(@PathVariable Long id) { return Result.ok(performanceMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody BizPerformance bp) { performanceMapper.insert(bp); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody BizPerformance bp) { bp.setId(id); performanceMapper.updateById(bp); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { performanceMapper.deleteById(id); return Result.ok(); }

    // ===== 聚合看板 =====

    /** 总业绩概览：总金额、记录数、本月金额 */
    @ApiOperation("查询")
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = performanceMapper.selectOverview();
        // 环比计算：上月同期
        LocalDate now = LocalDate.now();
        LocalDate lastMonthStart = now.minusMonths(1).withDayOfMonth(1);
        LocalDate lastMonthEnd = lastMonthStart.plusMonths(1).minusDays(1);
        String today = now.format(DF);
        return Result.ok(data);
    }

    /** 趋势：按日/周/月/年 */
    @ApiOperation("查询")
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "month") String period) {
        LocalDate now = LocalDate.now();
        String groupExpr, startDate, endDate;
        switch (period) {
            case "day":
                groupExpr = "DATE_FORMAT(performance_date,'%Y-%m-%d')";
                startDate = now.minusDays(30).format(DF);
                endDate = now.format(DF);
                break;
            case "week":
                groupExpr = "DATE_FORMAT(performance_date,'%Y-%u')";
                startDate = now.minusWeeks(12).format(DF);
                endDate = now.format(DF);
                break;
            case "year":
                groupExpr = "DATE_FORMAT(performance_date,'%Y-%m')";
                startDate = now.minusYears(1).format(DF);
                endDate = now.format(DF);
                break;
            case "month":
            default:
                groupExpr = "DATE_FORMAT(performance_date,'%Y-%m')";
                startDate = now.minusMonths(12).format(DF);
                endDate = now.format(DF);
                break;
        }
        return Result.ok(performanceMapper.selectTrend(groupExpr, startDate, endDate));
    }

    /** 分布：按分类/来源 */
    @ApiOperation("查询")
    @GetMapping("/distribution")
    public Result<List<Map<String, Object>>> distribution(
            @RequestParam(defaultValue = "category") String dimension,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        String dim = "category".equals(dimension) ? "category" : "source";
        String dimName = "category".equals(dimension) ? "业绩分类" : "业绩来源";
        return Result.ok(performanceMapper.selectDistribution(dimName, dim, startDate, endDate));
    }

    // ===== 画像 =====

    @ApiOperation("查询")
    @GetMapping("/portrait/page")
    public Result<PageResult<BizPersonnelPortrait>> portraitPage(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long personnelId) {
        LambdaQueryWrapper<BizPersonnelPortrait> qw = new LambdaQueryWrapper<>();
        if (personnelId != null) qw.eq(BizPersonnelPortrait::getPersonnelId, personnelId);
        qw.orderByDesc(BizPersonnelPortrait::getStatMonth);
        Page<BizPersonnelPortrait> p = portraitMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping("/portrait") public Result<Void> addPortrait(@RequestBody BizPersonnelPortrait pp) { portraitMapper.insert(pp); return Result.ok(); }
    @PutMapping("/portrait/{id}") public Result<Void> updatePortrait(@PathVariable Long id, @RequestBody BizPersonnelPortrait pp) { pp.setId(id); portraitMapper.updateById(pp); return Result.ok(); }
}
