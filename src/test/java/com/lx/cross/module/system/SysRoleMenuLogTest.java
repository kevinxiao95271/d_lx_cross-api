package com.lx.cross.module.system;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.module.system.controller.*;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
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

/**
 * 角色/菜单/日志/文件 模块单元测试
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test","spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SysRoleMenuLogTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private SysRoleMapper roleMapper;
    @MockBean private SysRoleMenuMapper roleMenuMapper;
    @MockBean private SysMenuMapper menuMapper;
    @MockBean private SysLoginLogMapper loginLogMapper;
    @MockBean private SysOperLogMapper operLogMapper;
    @MockBean private SysFileMapper fileMapper;
    @MockBean private SysUserMapper userMapper;
    @MockBean private com.lx.cross.module.system.mapper.ApiKeyMapper apiKeyMapper;

    // ============ 角色 ============
    @Test @Order(1) void testRoleList() throws Exception {
        List<SysRole> roles = Arrays.asList(buildRole(1L,"超级管理员","SUPER_ADMIN"),buildRole(2L,"管理员","ADMIN"),buildRole(3L,"操作员","OPERATOR"),buildRole(4L,"审计员","AUDITOR"));
        when(roleMapper.selectList(any())).thenReturn(roles);
        mockMvc.perform(get("/api/sys/role/list")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.length()").value(4));
    }
    @Test @Order(2) void testRolePage() throws Exception {
        when(roleMapper.selectPage(any(),any())).thenReturn(buildPage(Collections.emptyList(),5L,1,10));
        mockMvc.perform(get("/api/sys/role/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @Order(3) void testRoleMenus() throws Exception {
        when(roleMenuMapper.selectList(any())).thenReturn(new ArrayList<>());
        when(menuMapper.selectList(any())).thenReturn(new ArrayList<>());
        mockMvc.perform(get("/api/sys/role/1/menus")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @Order(4) void testRoleDetail() throws Exception {
        when(roleMapper.selectById(1L)).thenReturn(buildRole(1L,"超级管理员","SUPER_ADMIN"));
        mockMvc.perform(get("/api/sys/role/1")).andExpect(jsonPath("$.data.name").value("超级管理员"));
    }

    // ============ 菜单 ============
    @Test @Order(5) void testMenuTree() throws Exception {
        List<SysMenu> menus = new ArrayList<>();
        SysMenu m = new SysMenu();m.setId(1L);m.setMenuName("系统管理");m.setParentId(0L);m.setMenuType("1");m.setSort(1);
        menus.add(m);
        when(menuMapper.selectList(any())).thenReturn(menus);
        mockMvc.perform(get("/api/sys/menu/tree")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @Order(6) void testMenuList() throws Exception {
        when(menuMapper.selectList(any())).thenReturn(new ArrayList<>());
        mockMvc.perform(get("/api/sys/menu/list")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ 日志 ============
    @Test @Order(7) void testLoginLogPage() throws Exception {
        when(loginLogMapper.selectPage(any(),any())).thenReturn(buildPage(Collections.emptyList(),73L,1,10));
        mockMvc.perform(get("/api/sys/log/login/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @Order(8) void testLoginLogByStatus() throws Exception {
        when(loginLogMapper.selectList(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/sys/log/login/page").param("status","1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @Order(9) void testOperLogPage() throws Exception {
        when(operLogMapper.selectPage(any(),any())).thenReturn(buildPage(Collections.emptyList(),366L,1,10));
        mockMvc.perform(get("/api/sys/log/oper/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @Order(10) void testOperLogByModule() throws Exception {
        when(operLogMapper.selectList(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/sys/log/oper/page").param("module","系统管理")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ 文件 ============
    @Test @Order(11) void testFilePage() throws Exception {
        when(fileMapper.selectPage(any(),any())).thenReturn(buildPage(Collections.emptyList(),2L,1,10));
        mockMvc.perform(get("/api/sys/file/page")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ API密钥 ============
    @Test @Order(12) void testApiKeyPage() throws Exception {
        when(apiKeyMapper.selectPage(any(),any())).thenReturn(buildPage(Collections.emptyList(),1L,1,10));
        mockMvc.perform(get("/api/key/page")).andExpect(jsonPath("$.code").value(200));
    }

    private SysRole buildRole(Long id, String name, String code) { SysRole r = new SysRole();r.setId(id);r.setRoleName(name);r.setRoleKey(code);r.setStatus(1);return r; }
    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t, int p, int s) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> pp = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(p,s);pp.setRecords(r);pp.setTotal(t);return pp;
    }
}
