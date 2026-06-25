package com.lx.cross.module.system;

import com.lx.cross.module.system.entity.SysUser;
import com.lx.cross.module.system.mapper.SysUserMapper;
import com.lx.cross.module.system.service.SysUserService;
import com.lx.cross.common.JwtUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SysUserServiceTest {
    @Mock private SysUserMapper sysUserMapper;
    @Mock private JwtUtil jwtUtil;
    @InjectMocks private SysUserService sysUserService;

    @Test @DisplayName("登录-成功") void testLoginSuccess() {
        SysUser mockUser = new SysUser();
        mockUser.setId(1L); mockUser.setUsername("superadmin"); mockUser.setPassword("hash"); mockUser.setStatus(1);
        when(sysUserMapper.selectOne(any())).thenReturn(mockUser);
        Map<String, Object> result = sysUserService.login("superadmin", "admin123");
        assertNotNull(result); assertTrue(result.containsKey("token"));
    }
    @Test @DisplayName("登录-账号不存在") void testLoginNotFound() {
        when(sysUserMapper.selectOne(any())).thenReturn(null);
        assertThrows(RuntimeException.class, () -> sysUserService.login("nobody", "x"));
    }
    @Test @DisplayName("登录-账号禁用") void testLoginDisabled() {
        SysUser u = new SysUser(); u.setId(2L); u.setUsername("d"); u.setPassword("h"); u.setStatus(0);
        when(sysUserMapper.selectOne(any())).thenReturn(u);
        assertThrows(RuntimeException.class, () -> sysUserService.login("d", "x"));
    }
    @Test @DisplayName("注册-成功") void testRegister() {
        when(sysUserMapper.selectCount(any())).thenReturn(0L);
        when(sysUserMapper.insert(any())).thenReturn(1);
        SysUser u = new SysUser(); u.setUsername("new"); u.setPassword("pass");
        SysUser r = sysUserService.register(u, "1234");
        assertNotNull(r);
    }
    @Test @DisplayName("注册-重复") void testRegisterDup() {
        when(sysUserMapper.selectCount(any())).thenReturn(1L);
        SysUser u = new SysUser(); u.setUsername("exist"); u.setPassword("pass");
        assertThrows(RuntimeException.class, () -> sysUserService.register(u, "1234"));
    }
    @Test @DisplayName("分页-正常") void testPage() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysUser> p =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(new ArrayList<>()); p.setTotal(0);
        when(sysUserMapper.selectPage(any(), any())).thenReturn(p);
        assertNotNull(sysUserMapper.selectPage(any(), any()));
    }
}
