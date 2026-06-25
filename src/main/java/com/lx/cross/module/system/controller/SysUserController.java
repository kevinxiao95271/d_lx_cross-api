package com.lx.cross.module.system.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.lx.cross.common.*;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.service.SysUserService;
import com.lx.cross.module.system.service.SysPermissionService;
import com.lx.cross.module.system.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/api/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;
    private final SysPermissionService permissionService;
    private final SysLoginLogMapper loginLogMapper;
    private final SysUserDeviceMapper deviceMapper;

    @PostMapping("/register")
    @RequirePermission
    public Result<SysUser> register(@RequestBody @Valid SysUser user, @RequestParam String code) {
        return Result.ok(userService.register(user, code));
    }

    @PostMapping("/login")
    @RequirePermission
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String account = body.get("account");
        String password = body.get("password");
        Map<String, Object> loginInfo = userService.login(account, password);

        // 记录登录日志
        SysLoginLog log = new SysLoginLog();
        log.setUserId((Long) loginInfo.get("userId"));
        log.setUsername((String) loginInfo.get("username"));
        log.setIp(body.get("ip"));
        log.setDevice(body.get("device"));
        log.setStatus(1);
        loginLogMapper.insert(log);

        return Result.ok(loginInfo);
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/current")
    @RequirePermission
    public Result<Map<String, Object>> currentUser() {
        LoginUser lu = UserContext.get();
        if (lu == null) return Result.fail(401, "未登录");
        SysUser user = userService.getById(lu.getUserId());
        if (user == null) return Result.fail(401, "用户不存在");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());
        result.put("realName", user.getRealName());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("userType", user.getUserType());
        result.put("gender", user.getGender());
        result.put("status", user.getStatus());
        result.put("lastLoginTime", user.getLastLoginTime());
        result.put("roles", permissionService.getRoleKeys(user.getId()));
        result.put("permissions", permissionService.getPermissions(user.getId()));
        return Result.ok(result);
    }

    @GetMapping("/page")
    @RequirePermission("sys:user:query")
    public Result<PageResult<SysUser>> page(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String username,
                                             @RequestParam(required = false) String phone,
                                             @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (username != null) qw.like(SysUser::getUsername, username);
        if (phone != null) qw.like(SysUser::getPhone, phone);
        if (status != null) qw.eq(SysUser::getStatus, status);
        qw.orderByDesc(SysUser::getId);
        Page<SysUser> p = userService.page(new Page<>(page, size), qw);
        // 脱敏
        p.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @GetMapping("/{id}")
    @RequirePermission("sys:user:query")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser u = userService.getById(id);
        if (u != null) u.setPassword(null);
        return Result.ok(u);
    }

    @PutMapping("/{id}")
    @RequirePermission("sys:user:update")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        user.setPassword(null); // 不允许通过此接口修改密码
        userService.updateById(user);
        return Result.ok();
    }

    @PutMapping("/{id}/password")
    @RequirePermission
    public Result<Void> updatePassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        SysUser user = userService.getById(id);
        if (!cn.hutool.crypto.digest.BCrypt.checkpw(body.get("oldPassword"), user.getPassword()))
            return Result.fail("旧密码错误");
        user.setPassword(cn.hutool.crypto.digest.BCrypt.hashpw(body.get("newPassword")));
        userService.updateById(user);
        return Result.ok();
    }

    @GetMapping("/devices")
    @RequirePermission
    public Result<?> devices(@RequestParam Long userId) {
        return Result.ok(deviceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUserDevice>()
                        .eq(SysUserDevice::getUserId, userId)));
    }

    @DeleteMapping("/device/{id}")
    @RequirePermission
    public Result<Void> deleteDevice(@PathVariable Long id) {
        deviceMapper.deleteById(id);
        return Result.ok();
    }
}
