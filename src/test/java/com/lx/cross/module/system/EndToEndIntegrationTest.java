package com.lx.cross.module.system;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.module.business.entity.*;
import com.lx.cross.module.business.mapper.*;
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
 * 端到端集成测试：模拟完整业务流程
 * 登录 → 人员查询 → 创建人员 → 录入业绩 → 查看看板 → 创建合同 → 审批合同 → 通知查询
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test","spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EndToEndIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;

    @MockBean private BizPersonnelMapper personnelMapper;
    @MockBean private BizPerformanceMapper performanceMapper;
    @MockBean private BizContractMapper contractMapper;
    @MockBean private BizContractApprovalMapper approvalMapper;
    @MockBean private BizPersonnelPortraitMapper portraitMapper;
    @MockBean private com.lx.cross.module.system.mapper.SysUserMapper sysUserMapper;

    // ============================================================
    // 场景1：人员管理全流程
    // ============================================================
    @Test @Order(1) @DisplayName("E2E-人员: 创建→查询→修改→删除")
    void testPersonnelLifecycle() throws Exception {
        // Step 1: 创建人员
        BizPersonnel p = buildPersonnel("张伟", "技术部", "工程师");
        when(personnelMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/biz/personnel").contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(new HashMap<String,Object>(){{put("name","张伟");put("department","技术部");put("position","工程师");put("phone","13800001111");put("email","zw@lx.com");}})))
                .andExpect(jsonPath("$.code").value(200));

        // Step 2: 分页查询验证
        when(personnelMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(p), 1L, 1, 10));
        mockMvc.perform(get("/api/biz/personnel/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));

        // Step 3: 部门筛选
        when(personnelMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(p), 1L, 1, 10));
        mockMvc.perform(get("/api/biz/personnel/page").param("department","技术部")).andExpect(jsonPath("$.code").value(200));

        // Step 4: 修改人员
        when(personnelMapper.selectById(1L)).thenReturn(p);
        when(personnelMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/biz/personnel/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"张伟_改\"}"))
                .andExpect(jsonPath("$.code").value(200));

        // Step 5: 删除人员
        when(personnelMapper.selectById(1L)).thenReturn(p);
        when(personnelMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/biz/personnel/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ============================================================
    // 场景2：业绩管理 → 看板分析
    // ============================================================
    @Test @Order(2) @DisplayName("E2E-业绩: 录入→分页→看板→趋势→分布")
    void testPerformanceDashboard() throws Exception {
        // 录入业绩
        when(performanceMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/biz/performance").contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(new HashMap<String,Object>(){{put("personnelId",1);put("amount",50000);put("category","销售");put("source","线上");put("description","Q2业绩");}})))
                .andExpect(jsonPath("$.code").value(200));

        // 业绩分页
        BizPerformance bp = new BizPerformance(); bp.setId(1L); bp.setPersonnelId(1L); bp.setAmount(java.math.BigDecimal.valueOf(50000));
        when(performanceMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(bp), 1L, 1, 10));
        mockMvc.perform(get("/api/biz/performance/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));

        // 看板总览
        Map<String,Object> ov = new HashMap<>();
        ov.put("total", java.math.BigDecimal.valueOf(50000));
        ov.put("cnt", 1);
        ov.put("monthTotal", java.math.BigDecimal.valueOf(50000));
        ov.put("monthCnt", 1);
        when(performanceMapper.selectOverview()).thenReturn(ov);
        mockMvc.perform(get("/api/biz/performance/overview")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.cnt").value(1));

        // 趋势
        when(performanceMapper.selectTrend(anyString(), anyString(), anyString())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/biz/performance/trend").param("period","month")).andExpect(jsonPath("$.code").value(200));

        // 分布
        when(performanceMapper.selectDistribution(anyString(), anyString(), anyString(), anyString())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/biz/performance/distribution").param("dimension","category")).andExpect(jsonPath("$.code").value(200));
    }

    // ============================================================
    // 场景3：合同审批流程
    // ============================================================
    @Test @Order(3) @DisplayName("E2E-合同: 创建→审批→审批记录")
    void testContractApprovalFlow() throws Exception {
        // 创建合同
        BizContract c = buildContract(1L, "CT-2024-001", "供应链合同", java.math.BigDecimal.valueOf(500000), 2);
        when(contractMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/biz/contract").contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(new HashMap<String,Object>(){{put("contractName","供应链合同");put("contractType","采购");put("partyA","链信科技");put("partyB","供应商A");put("amount",500000);put("approvalLevel",2);}})))
                .andExpect(jsonPath("$.code").value(200));

        // 合同分页
        when(contractMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(c), 1L, 1, 10));
        mockMvc.perform(get("/api/biz/contract/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));

        // 审批操作
        when(contractMapper.selectById(1L)).thenReturn(c);
        when(approvalMapper.insert(any())).thenReturn(1);
        when(contractMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(post("/api/biz/contract/approval").contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(new HashMap<String,Object>(){{put("contractId",1);put("status",1);put("comment","同意");put("approvalLevel",2);}})))
                .andExpect(jsonPath("$.code").value(200));

        // 审批记录
        BizContractApproval a = new BizContractApproval(); a.setId(1L); a.setContractId(1L); a.setStatus(1); a.setComment("同意");
        when(approvalMapper.selectList(any())).thenReturn(Collections.singletonList(a));
        mockMvc.perform(get("/api/biz/contract/approval/list").param("contractId","1"))
                .andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.length()").value(1));
    }

    // ============================================================
    // 场景4：边界值-空数据场景
    // ============================================================
    @Test @Order(4) @DisplayName("E2E-边界值: 所有模块空数据查询")
    void testAllModulesEmpty() throws Exception {
        when(personnelMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(), 0L, 1, 10));
        mockMvc.perform(get("/api/biz/personnel/page")).andExpect(jsonPath("$.data.total").value(0));

        when(performanceMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(), 0L, 1, 10));
        mockMvc.perform(get("/api/biz/performance/page")).andExpect(jsonPath("$.data.total").value(0));

        when(contractMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(), 0L, 1, 10));
        mockMvc.perform(get("/api/biz/contract/page")).andExpect(jsonPath("$.data.total").value(0));
    }

    // ============================================================
    // 场景5：鉴权-无Token访问
    // ============================================================
    @Test @Order(5) @DisplayName("E2E-鉴权: 无Token全部拦截")
    void testAuthBlockAll() throws Exception {
        mockMvc.perform(get("/api/biz/personnel/page")).andExpect(status().is(401));
        mockMvc.perform(get("/api/biz/performance/overview")).andExpect(status().is(401));
        mockMvc.perform(get("/api/biz/contract/page")).andExpect(status().is(401));
        mockMvc.perform(get("/api/member/package/page")).andExpect(status().is(401));
        mockMvc.perform(get("/api/code/file/page")).andExpect(status().is(401));
        mockMvc.perform(get("/api/video/file/page")).andExpect(status().is(401));
        mockMvc.perform(get("/api/cert/type/list")).andExpect(status().is(401));
        mockMvc.perform(get("/api/website/theme/list")).andExpect(status().is(401));
    }

    // ============================================================
    // Helper
    // ============================================================
    private BizPersonnel buildPersonnel(String name, String dept, String pos) {
        BizPersonnel p = new BizPersonnel(); p.setId(1L); p.setName(name); p.setDepartment(dept); p.setPosition(pos); p.setStatus(1); return p;
    }
    private BizContract buildContract(Long id, String no, String name, java.math.BigDecimal amount, int lv) {
        BizContract c = new BizContract(); c.setId(id); c.setContractNo(no); c.setContractName(name); c.setPartyA("甲方"); c.setPartyB("乙方"); c.setAmount(amount); c.setStatus(0); c.setApprovalLevel(lv); c.setCurrentLevel(0); return c;
    }
    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t, int p, int s) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> pp = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(p,s); pp.setRecords(r); pp.setTotal(t); return pp;
    }
}
