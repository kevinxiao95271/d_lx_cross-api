package com.lx.cross.module.system.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SysUserService extends ServiceImpl<SysUserMapper, SysUser> {

    private final SysUserRoleMapper userRoleMapper;
    private final SysVerifyCodeMapper verifyCodeMapper;
    private final SysPermissionService permissionService;
    private final JwtUtil jwtUtil;

    public SysUser register(SysUser user, String code) {
        // 校验验证码
        LambdaQueryWrapper<SysVerifyCode> qw = new LambdaQueryWrapper<>();
        qw.eq(SysVerifyCode::getTarget, user.getPhone())
          .eq(SysVerifyCode::getType, "REGISTER")
          .eq(SysVerifyCode::getUsed, 0)
          .gt(SysVerifyCode::getExpireTime, LocalDateTime.now())
          .orderByDesc(SysVerifyCode::getId).last("LIMIT 1");
        SysVerifyCode vc = verifyCodeMapper.selectOne(qw);
        if (vc == null || !vc.getCode().equals(code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        vc.setUsed(1);
        verifyCodeMapper.updateById(vc);

        if (lambdaQuery().eq(SysUser::getUsername, user.getUsername()).count() > 0)
            throw new RuntimeException("用户名已存在");
        if (user.getPhone() != null && lambdaQuery().eq(SysUser::getPhone, user.getPhone()).count() > 0)
            throw new RuntimeException("手机号已注册");

        // BCrypt加密密码
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        save(user);

        // 注册后分配默认角色（操作员角色id=3）
        SysUserRole ur = new SysUserRole();
        ur.setUserId(user.getId());
        ur.setRoleId(3L);
        userRoleMapper.insert(ur);

        return user;
    }

    public Map<String, Object> login(String account, String password) {
        SysUser user = lambdaQuery()
                .and(w -> w.eq(SysUser::getUsername, account).or().eq(SysUser::getPhone, account))
                .one();
        if (user == null) throw new RuntimeException("用户不存在");
        if (user.getStatus() == 0) throw new RuntimeException("账号已被冻结");
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now()))
            throw new RuntimeException("账号已锁定，请稍后再试");

        // BCrypt密码校验
        if (!BCrypt.checkpw(password, user.getPassword())) {
            int errors = (user.getLoginErrors() == null ? 0 : user.getLoginErrors()) + 1;
            user.setLoginErrors(errors);
            if (errors >= 5) user.setLockedUntil(LocalDateTime.now().plusMinutes(60));
            updateById(user);
            throw new RuntimeException("密码错误");
        }

        user.setLoginErrors(0);
        user.setLockedUntil(null);
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        // 签发JWT
        String token = jwtUtil.createToken(user.getId(), user.getUsername());

        // 查询角色和权限
        List<String> roles = permissionService.getRoleKeys(user.getId());
        Set<String> perms = permissionService.getPermissions(user.getId());

        // 返回登录信息（不包含密码）
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());
        result.put("userType", user.getUserType());
        result.put("roles", roles);
        result.put("permissions", perms);
        return result;
    }
}
