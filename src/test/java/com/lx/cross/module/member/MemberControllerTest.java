package com.lx.cross.module.member;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.module.member.entity.*;
import com.lx.cross.module.member.mapper.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 会员管理Controller单元测试
 * 覆盖：套餐分页/列表, 用户会员分页, 消费记录分页
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test", "spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MemberControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private MemberPackageMapper packageMapper;
    @MockBean private UserMemberMapper userMemberMapper;
    @MockBean private MemberConsumptionMapper consumptionMapper;

    // ============ 会员套餐 ============

    @Test @Order(1) @DisplayName("套餐分页")
    void testPackagePage() throws Exception {
        when(packageMapper.selectPage(any(), any())).thenReturn(buildPage(Arrays.asList(buildPackage(1L,"基础版",99), buildPackage(2L,"专业版",299), buildPackage(3L,"企业版",999)), 3L, 1, 10));
        mockMvc.perform(get("/api/member/package/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(3));
    }

    @Test @Order(2) @DisplayName("套餐列表-启用")
    void testPackageList() throws Exception {
        when(packageMapper.selectList(any())).thenReturn(Arrays.asList(buildPackage(1L,"基础版",99)));
        mockMvc.perform(get("/api/member/package/list")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(3) @DisplayName("新增套餐")
    void testAddPackage() throws Exception {
        when(packageMapper.insert(any())).thenReturn(1);
        Map<String,Object> b = new HashMap<>();
        b.put("packageName","钻石版");b.put("price",1999);b.put("durationDays",365);b.put("status",1);
        mockMvc.perform(post("/api/member/package").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(b))).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(4) @DisplayName("修改套餐")
    void testUpdatePackage() throws Exception {
        when(packageMapper.selectById(1L)).thenReturn(buildPackage(1L,"基础版",99));
        when(packageMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/member/package/1").contentType(MediaType.APPLICATION_JSON).content("{\"price\":199}")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(5) @DisplayName("删除套餐")
    void testDeletePackage() throws Exception {
        when(packageMapper.selectById(1L)).thenReturn(new MemberPackage());
        when(packageMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/member/package/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ 用户会员 ============

    @Test @Order(6) @DisplayName("用户会员分页")
    void testUserMemberPage() throws Exception {
        UserMember m = new UserMember(); m.setId(1L);m.setUserId(5L);m.setPackageId(1L);m.setStatus(1);
        when(userMemberMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(m), 1L, 1, 10));
        mockMvc.perform(get("/api/member/user/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));
    }

    @Test @Order(7) @DisplayName("用户会员筛选-userId")
    void testUserMemberByUser() throws Exception {
        when(userMemberMapper.selectList(any())).thenReturn(new ArrayList<>());
        mockMvc.perform(get("/api/member/user/page").param("userId","5")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(8) @DisplayName("新增用户会员")
    void testAddUserMember() throws Exception {
        when(userMemberMapper.insert(any())).thenReturn(1);
        Map<String,Object> b = new HashMap<>();b.put("userId",10);b.put("packageId",1);b.put("status",1);
        mockMvc.perform(post("/api/member/user").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(b))).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(9) @DisplayName("修改用户会员-续费")
    void testRenewUserMember() throws Exception {
        UserMember m = new UserMember();m.setId(1L);m.setUserId(5L);m.setStatus(1);m.setExpireTime(LocalDateTime.now());
        when(userMemberMapper.selectById(1L)).thenReturn(m);
        when(userMemberMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/member/user/1").contentType(MediaType.APPLICATION_JSON).content("{\"expireTime\":\"2027-01-01T00:00:00\"}")).andExpect(jsonPath("$.code").value(200));
    }

    // ============ 消费记录 ============

    @Test @Order(10) @DisplayName("消费记录分页")
    void testConsumptionPage() throws Exception {
        MemberConsumption c = new MemberConsumption();c.setId(1L);c.setUserId(5L);c.setPackageId(1L);c.setAmount(BigDecimal.valueOf(99));c.setPaymentMethod("微信");c.setStatus(1);
        when(consumptionMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(c), 1L, 1, 10));
        mockMvc.perform(get("/api/member/consumption/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));
    }

    @Test @Order(11) @DisplayName("消费记录筛选-userId")
    void testConsumptionByUser() throws Exception {
        when(consumptionMapper.selectList(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/member/consumption/page").param("userId","5")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(12) @DisplayName("新增消费记录")
    void testAddConsumption() throws Exception {
        when(consumptionMapper.insert(any())).thenReturn(1);
        Map<String,Object> b = new HashMap<>();b.put("userId",10);b.put("packageId",1);b.put("amount",299);b.put("paymentMethod","支付宝");
        mockMvc.perform(post("/api/member/consumption").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(b))).andExpect(jsonPath("$.code").value(200));
    }

    // ============ Helper ============

    private MemberPackage buildPackage(Long id, String name, int price) {
        MemberPackage p = new MemberPackage();p.setId(id);p.setPackageName(name);p.setPrice(BigDecimal.valueOf(price));p.setDurationDays(365);p.setStatus(1);return p;
    }
    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t, int p, int s) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> pp = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(p,s);pp.setRecords(r);pp.setTotal(t);return pp;
    }
}
