package com.lx.cross.module.system.service;

import com.lx.cross.module.system.entity.SysMenu;
import com.lx.cross.module.system.entity.SysRole;
import com.lx.cross.module.system.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysPermissionService {

    private final SysUserRoleMapper userRoleMapper;

    /**
     * 查询用户的角色标识列表
     */
    public List<String> getRoleKeys(Long userId) {
        return userRoleMapper.selectRoleKeysByUserId(userId);
    }

    /**
     * 查询用户的权限标识集合
     */
    public Set<String> getPermissions(Long userId) {
        return userRoleMapper.selectPermsByUserId(userId);
    }
}
