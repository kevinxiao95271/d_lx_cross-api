package com.lx.cross.module.business.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.PageResult;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.common.UserContext;
import com.lx.cross.module.business.entity.*;
import com.lx.cross.module.business.mapper.*;
import com.lx.cross.module.system.notification.NotificationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Api(tags = "合同管理")
@RestController
@RequestMapping("/api/biz/contract")
@RequiredArgsConstructor
@RequirePermission
public class BizContractController {
    private final BizContractMapper contractMapper;
    private final BizContractApprovalMapper approvalMapper;
    private final NotificationService notificationService;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<BizContract>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long createBy, @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<BizContract> qw = new LambdaQueryWrapper<>();
        if (createBy != null) qw.eq(BizContract::getCreateBy, createBy);
        if (status != null) qw.eq(BizContract::getStatus, status);
        qw.orderByDesc(BizContract::getId);
        Page<BizContract> p = contractMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}") public Result<BizContract> getById(@PathVariable Long id) { return Result.ok(contractMapper.selectById(id)); }
    @PostMapping public Result<Void> add(@RequestBody BizContract c) { contractMapper.insert(c); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody BizContract c) { c.setId(id); contractMapper.updateById(c); return Result.ok(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { contractMapper.deleteById(id); return Result.ok(); }

    @GetMapping("/approval/list") public Result<?> approvals(@RequestParam Long contractId) { return Result.ok(approvalMapper.selectList(new LambdaQueryWrapper<BizContractApproval>().eq(BizContractApproval::getContractId, contractId))); }
    @PostMapping("/approval")
    public Result<Void> approve(@RequestBody BizContractApproval a) {
        approvalMapper.insert(a);
        BizContract contract = contractMapper.selectById(a.getContractId());
        if (contract != null) {
            contract.setCurrentLevel(Math.max(contract.getCurrentLevel() != null ? contract.getCurrentLevel() : 0, a.getApprovalLevel() != null ? a.getApprovalLevel() : 1));
            if (a.getStatus() != null && a.getStatus() == 1) {
                if (contract.getCurrentLevel() >= (contract.getApprovalLevel() != null ? contract.getApprovalLevel() : 1)) {
                    contract.setStatus(1);
                }
                try { notificationService.notifyContractApproved(a.getContractId(), contract.getCreateBy() != null ? contract.getCreateBy() : UserContext.getUserId(), contract.getContractName(), contract.getCurrentLevel(), contract.getApprovalLevel() != null ? contract.getApprovalLevel() : 1); } catch (Exception ignored) {}
            } else {
                contract.setStatus(3);
                try { notificationService.notifyContractRejected(a.getContractId(), contract.getCreateBy() != null ? contract.getCreateBy() : UserContext.getUserId(), contract.getContractName(), a.getComment()); } catch (Exception ignored) {}
            }
            contractMapper.updateById(contract);
        }
        return Result.ok();
    }
}
