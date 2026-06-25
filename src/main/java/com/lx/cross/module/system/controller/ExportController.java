package com.lx.cross.module.system.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lx.cross.common.ExcelUtil;
import com.lx.cross.common.RequirePermission;
import com.lx.cross.common.Result;
import com.lx.cross.module.business.entity.BizContract;
import com.lx.cross.module.business.entity.BizPerformance;
import com.lx.cross.module.business.entity.BizPersonnel;
import com.lx.cross.module.business.mapper.BizContractMapper;
import com.lx.cross.module.business.mapper.BizPerformanceMapper;
import com.lx.cross.module.business.mapper.BizPersonnelMapper;
import com.lx.cross.module.member.entity.MemberConsumption;
import com.lx.cross.module.member.entity.MemberPackage;
import com.lx.cross.module.member.entity.UserMember;
import com.lx.cross.module.member.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 数据导出控制器
 */
@Api(tags = "Export")
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
@RequirePermission
public class ExportController {

    private final BizPersonnelMapper personnelMapper;
    private final BizPerformanceMapper performanceMapper;
    private final BizContractMapper contractMapper;
    private final MemberPackageMapper packageMapper;
    private final UserMemberMapper userMemberMapper;
    private final MemberConsumptionMapper consumptionMapper;

    @ApiOperation("查询")
    @GetMapping("/personnel")
    public void exportPersonnel(HttpServletResponse response,
                                 @RequestParam(required = false) String department) throws IOException {
        LambdaQueryWrapper<BizPersonnel> qw = new LambdaQueryWrapper<>();
        if (department != null) qw.eq(BizPersonnel::getDepartment, department);
        qw.orderByDesc(BizPersonnel::getId);
        List<BizPersonnel> list = personnelMapper.selectList(qw);
        ExcelUtil.exportPersonnel(list, response);
    }

    @ApiOperation("查询")
    @GetMapping("/performance")
    public void exportPerformance(HttpServletResponse response,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) throws IOException {
        LambdaQueryWrapper<BizPerformance> qw = new LambdaQueryWrapper<>();
        if (startDate != null) qw.ge(BizPerformance::getPerformanceDate, startDate);
        if (endDate != null) qw.le(BizPerformance::getPerformanceDate, endDate);
        qw.orderByDesc(BizPerformance::getPerformanceDate);
        List<BizPerformance> list = performanceMapper.selectList(qw);
        ExcelUtil.exportPerformance(list, response);
    }

    @ApiOperation("查询")
    @GetMapping("/contract")
    public void exportContract(HttpServletResponse response,
                                @RequestParam(required = false) Integer status) throws IOException {
        LambdaQueryWrapper<BizContract> qw = new LambdaQueryWrapper<>();
        if (status != null) qw.eq(BizContract::getStatus, status);
        qw.orderByDesc(BizContract::getId);
        List<BizContract> list = contractMapper.selectList(qw);
        ExcelUtil.exportContract(list, response);
    }

    @ApiOperation("查询")
    @GetMapping("/member/package")
    public void exportPackage(HttpServletResponse response) throws IOException {
        List<MemberPackage> list = packageMapper.selectList(new LambdaQueryWrapper<MemberPackage>().orderByAsc(MemberPackage::getSort));
        ExcelUtil.exportMemberPackages(list, response);
    }

    @ApiOperation("查询")
    @GetMapping("/member/user")
    public void exportUserMember(HttpServletResponse response) throws IOException {
        List<UserMember> list = userMemberMapper.selectList(new LambdaQueryWrapper<UserMember>().orderByDesc(UserMember::getId));
        ExcelUtil.exportUserMembers(list, response);
    }

    @ApiOperation("查询")
    @GetMapping("/member/consumption")
    public void exportConsumption(HttpServletResponse response) throws IOException {
        List<MemberConsumption> list = consumptionMapper.selectList(new LambdaQueryWrapper<MemberConsumption>().orderByDesc(MemberConsumption::getId));
        ExcelUtil.exportConsumptions(list, response);
    }
}
