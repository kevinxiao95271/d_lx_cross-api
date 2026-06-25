package com.lx.cross.module.system;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.module.system.controller.SysUserController;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
import com.lx.cross.common.JwtUtil;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 鉴权测试：验证无Token/无效Token/无权访问
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test","spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthInterceptorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SysUserMapper sysUserMapper;

    @MockBean
    private JwtUtil jwtUtil;

    @Test @Order(1) @DisplayName("无Token-用户分页-返回401")
    void testNoTokenUserPage() throws Exception {
        mockMvc.perform(get("/api/sys/user/page")).andExpect(status().is(401));
    }

    @Test @Order(2) @DisplayName("无Token-人员分页-返回401")
    void testNoTokenPersonnelPage() throws Exception {
        mockMvc.perform(get("/api/biz/personnel/page")).andExpect(status().is(401));
    }

    @Test @Order(3) @DisplayName("无Token-合同分页-返回401")
    void testNoTokenContractPage() throws Exception {
        mockMvc.perform(get("/api/biz/contract/page")).andExpect(status().is(401));
    }

    @Test @Order(4) @DisplayName("无Token-业绩看板-返回401")
    void testNoTokenOverview() throws Exception {
        mockMvc.perform(get("/api/biz/performance/overview")).andExpect(status().is(401));
    }

    @Test @Order(5) @DisplayName("无Token-会员套餐-返回401")
    void testNoTokenMemberPackage() throws Exception {
        mockMvc.perform(get("/api/member/package/page")).andExpect(status().is(401));
    }

    @Test @Order(6) @DisplayName("无效Token-返回401")
    void testInvalidToken() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").header("Authorization", "Bearer invalid_token_xxx"))
                .andExpect(status().is(401));
    }

    @Test @Order(7) @DisplayName("过期Token-返回401")
    void testExpiredToken() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").header("Authorization", "Bearer eyJhbGci.eyJleHAiOjE.MockExpired"))
                .andExpect(status().is(401));
    }

    @Test @Order(8) @DisplayName("Token格式错误-返回401")
    void testMalformedToken() throws Exception {
        mockMvc.perform(get("/api/sys/user/page").header("Authorization", "NotBearer token"))
                .andExpect(status().is(401));
    }

    @Test @Order(9) @DisplayName("公开接口-登录-无需Token")
    void testLoginNoTokenOk() throws Exception {
        mockMvc.perform(post("/api/sys/user/login").contentType(MediaType.APPLICATION_JSON).content("{\"account\":\"x\",\"password\":\"x\"}"))
                .andExpect(status().is(200));
    }
}
