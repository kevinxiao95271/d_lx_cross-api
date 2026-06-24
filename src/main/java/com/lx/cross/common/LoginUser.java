package com.lx.cross.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 当前登录用户上下文
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    private Long userId;
    private String username;
    private Set<String> permissions;  // 权限标识集合，如 "sys:role:list"
    private List<String> roles;       // 角色标识，如 "admin"
}
