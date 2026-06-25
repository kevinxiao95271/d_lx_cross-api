package com.lx.cross.module.system;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.system.entity.SysUser;
import com.lx.cross.module.system.mapper.SysUserMapper;
import com.lx.cross.module.system.mapper.SysUserRoleMapper;
import com.lx.cross.module.system.service.SysUserService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SysUserControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private SysUserMapper sysUserMapper;
    @MockBean private SysUserRoleMapper sysUserRoleMapper;
    @MockBean private SysUserService sysUserService;
    @MockBean private JwtUtil jwtUtil;

    @Test @DisplayName("登录-成功") void testLoginSuccess() throws Exception {
        Map<String,Object> result = new HashMap<>();
        result.put("token", "mock-jwt-token"); result.put("userId", 1L); result.put("username","超级管理员");
        when(sysUserService.login(eq("superadmin"), eq("admin123"))).thenReturn(result);
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","superadmin");put("password","admin123");}})))
                .andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.token").value("mock-jwt-token"));
    }
    @Test @DisplayName("登录-账号不存在") void testLoginNotFound() throws Exception {
        when(sysUserService.login(eq("nobody"), anyString())).thenThrow(new RuntimeException("账号或密码错误"));
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","nobody");put("password","x");}})))
                .andExpect(jsonPath("$.code").value(500));
    }
    @Test @DisplayName("登录-密码错误") void testLoginWrongPass() throws Exception {
        when(sysUserService.login(eq("superadmin"), eq("wrong"))).thenThrow(new RuntimeException("账号或密码错误"));
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","superadmin");put("password","wrong");}})))
                .andExpect(jsonPath("$.code").value(500));
    }
    @Test @DisplayName("登录-空账号") void testLoginEmpty() throws Exception {
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","");put("password","123");}})))
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test @DisplayName("分页-默认") void testPageDefault() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildU(1L,"admin","管理员")),5L));
        mockMvc.perform(get("/api/sys/user/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(5));
    }
    @Test @DisplayName("分页-按username") void testPageByUsername() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildU(1L,"admin","管理员")),1L));
        mockMvc.perform(get("/api/sys/user/page").param("username","admin")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));
    }
    @Test @DisplayName("分页-按status") void testPageByStatus() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/sys/user/page").param("status","1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页-按phone") void testPageByPhone() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/sys/user/page").param("phone","13800138000")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页-空结果") void testPageEmpty() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/sys/user/page").param("username","zzz")).andExpect(jsonPath("$.data.total").value(0));
    }

    @Test @DisplayName("详情") void testGetById() throws Exception {
        when(sysUserMapper.selectById(1L)).thenReturn(buildU(1L,"admin","管理员"));
        mockMvc.perform(get("/api/sys/user/1")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.username").value("管理员"));
    }
    @Test @DisplayName("详情-不存在") void testGetByIdNotFound() throws Exception {
        when(sysUserMapper.selectById(999L)).thenReturn(null);
        mockMvc.perform(get("/api/sys/user/999")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @DisplayName("新增") void testAdd() throws Exception {
        when(sysUserMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/sys/user").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("username","新用户");put("password","pass");put("phone","180");put("email","a@b.com");put("status",1);}})))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("修改") void testUpdate() throws Exception {
        when(sysUserMapper.selectById(1L)).thenReturn(buildU(1L,"admin","管理员"));
        when(sysUserMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/sys/user/1").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"改\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("删除") void testDelete() throws Exception {
        when(sysUserMapper.selectById(1L)).thenReturn(buildU(1L,"admin","管理员"));
        when(sysUserMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/sys/user/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("删除-不存在") void testDeleteNotFound() throws Exception {
        when(sysUserMapper.selectById(999L)).thenReturn(null);
        mockMvc.perform(delete("/api/sys/user/999")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("当前用户") void testCurrentUser() throws Exception {
        when(sysUserMapper.selectById(anyLong())).thenReturn(buildU(1L,"admin","管理员"));
        mockMvc.perform(get("/api/sys/user/current")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @DisplayName("注册-成功") void testRegister() throws Exception {
        when(sysUserMapper.selectCount(any())).thenReturn(0L);
        when(sysUserMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/sys/user/register").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("username","reg");put("password","pass");}})))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("注册-已存在") void testRegisterDup() throws Exception {
        when(sysUserMapper.selectCount(any())).thenReturn(1L);
        mockMvc.perform(post("/api/sys/user/register").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("username","admin");put("password","pass");}})))
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test @DisplayName("修改密码") void testChangePass() throws Exception {
        when(sysUserMapper.selectById(1L)).thenReturn(buildU(1L,"admin","管理员"));
        when(sysUserMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/sys/user/password").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("oldPassword","old");put("newPassword","new");}})));
    }

    private SysUser buildU(Long id, String username, String realName) {
        SysUser u = new SysUser(); u.setId(id); u.setUsername(username); u.setRealName(realName); u.setPhone("138"); u.setEmail("a@b.com"); u.setStatus(1); return u;
    }

    @SuppressWarnings("unchecked")
    private com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysUser> buildPage(List<SysUser> recs, long total) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysUser> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(recs); p.setTotal(total); return p;
    }
}
