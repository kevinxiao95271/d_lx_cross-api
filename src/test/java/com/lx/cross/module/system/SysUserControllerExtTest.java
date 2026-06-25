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
class SysUserControllerExtTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private SysUserMapper sysUserMapper;
    @MockBean private SysUserRoleMapper sysUserRoleMapper;
    @MockBean private SysUserService sysUserService;
    @MockBean private JwtUtil jwtUtil;

    // ============ 分页边界值测试 ============
    @Test @DisplayName("分页边界-最小分页1条")
    void testPageMin1() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("page","1").param("size","1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页边界-标准分页10条")
    void testPageStd10() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("page","1").param("size","10")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页边界-大分页100条")
    void testPageLarge100() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("page","1").param("size","100")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页边界-超大页码")
    void testPageBigPage() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("page","999").param("size","10")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页边界-负数页码")
    void testPageNegPage() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").param("page","-1").param("size","10")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页边界-零页码")
    void testPageZeroPage() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").param("page","0").param("size","10")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ 登录等价类划分 ============
    @Test @DisplayName("登录-有效等价类") void testLoginValid() throws Exception {
        Map<String,Object> loginResult = new HashMap<>(); loginResult.put("token","mockToken"); loginResult.put("userId",1L); loginResult.put("username","test");
        when(sysUserService.login(eq("superadmin"), eq("admin123"))).thenReturn(loginResult);
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","superadmin");put("password","admin123");}})))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("登录-空账号") void testLoginEmptyAccount() throws Exception {
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","");put("password","123");}})))
                .andExpect(jsonPath("$.code").value(500));
    }
    @Test @DisplayName("登录-空密码") void testLoginEmptyPass() throws Exception {
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new HashMap<String,Object>(){{put("account","admin");put("password","");}})))
                .andExpect(jsonPath("$.code").value(500));
    }

    // ============ 用户状态组合 ============
    @Test @DisplayName("状态-正常用户") void testStatusActive() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("status","1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("状态-冻结用户") void testStatusFrozen() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").param("status","0")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("状态-待审核") void testStatusAudit() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").param("status","2")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ ID边界值 ============
    @Test @DisplayName("ID边界-零") void testIdZero() throws Exception {
        when(sysUserMapper.selectById(0L)).thenReturn(null);
        mockMvc.perform(get("/api/sys/user/0")).andExpect(jsonPath("$.code").isNumber());
    }
    @Test @DisplayName("ID边界-最大Long") void testIdMax() throws Exception {
        when(sysUserMapper.selectById(Long.MAX_VALUE)).thenReturn(null);
        mockMvc.perform(get("/api/sys/user/" + Long.MAX_VALUE)).andExpect(jsonPath("$.code").isNumber());
    }

    // ============ 逻辑覆盖：条件组合 ============
    @Test @DisplayName("逻辑覆盖-0条件") void testLogic0Filter() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("逻辑覆盖-1条件") void testLogic1Filter() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("username","test")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("逻辑覆盖-全条件") void testLogicAllFilter() throws Exception {
        when(sysUserMapper.selectPage(any(), any())).thenReturn(buildEmptyPage());
        mockMvc.perform(get("/api/sys/user/page").param("username","t").param("status","1").param("phone","138")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ 路径覆盖 CRUD ============
    @Test @DisplayName("路径覆盖-CRUD全流程") void testPathCRUD() throws Exception {
        SysUser u = new SysUser(); u.setId(1L); u.setUsername("u1"); u.setStatus(1);
        when(sysUserMapper.selectById(1L)).thenReturn(u);
        mockMvc.perform(get("/api/sys/user/1")).andExpect(jsonPath("$.code").value(200));
        when(sysUserMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/sys/user/1").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"u2\"}"))
                .andExpect(jsonPath("$.code").value(200));
        when(sysUserMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/sys/user/1")).andExpect(jsonPath("$.code").value(200));
    }

    @SuppressWarnings("unchecked")
    private com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysUser> buildEmptyPage() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysUser> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(Collections.emptyList()); p.setTotal(0); return p;
    }
}
