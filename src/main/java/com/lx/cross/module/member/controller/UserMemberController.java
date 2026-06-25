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

@Api(tags = "用户会员")
@RestController
@RequestMapping("/api/member/user")
@RequiredArgsConstructor
@RequirePermission
public class UserMemberController {
    private final UserMemberMapper userMemberMapper;

    @ApiOperation("查询")
    @GetMapping("/page")
    public Result<PageResult<UserMember>> page(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<UserMember> qw = new LambdaQueryWrapper<>();
        if (userId != null) qw.eq(UserMember::getUserId, userId);
        qw.orderByDesc(UserMember::getId);
        Page<UserMember> p = userMemberMapper.selectPage(new Page<>(page, size), qw);
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping public Result<Void> add(@RequestBody UserMember um) { userMemberMapper.insert(um); return Result.ok(); }
    @PutMapping("/{id}") public Result<Void> update(@PathVariable Long id, @RequestBody UserMember um) { um.setId(id); userMemberMapper.updateById(um); return Result.ok(); }
}
