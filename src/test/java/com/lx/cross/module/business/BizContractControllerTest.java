package com.lx.cross.module.business;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.module.business.controller.BizContractController;
import com.lx.cross.module.business.entity.*;
import com.lx.cross.module.business.mapper.*;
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
 * BizContractController 单元测试
 * 覆盖：合同分页/新增/修改/删除/详情/审批分页/审批操作
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test", "spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BizContractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BizContractMapper contractMapper;

    @MockBean
    private BizContractApprovalMapper approvalMapper;

    @MockBean
    private BizPersonnelMapper personnelMapper;

    // ============ 合同分页 ============

    @Test
    @Order(1)
    @DisplayName("合同分页-默认")
    void testPageDefault() throws Exception {
        List<BizContract> list = Arrays.asList(
                buildContract(1L, "CT-2024-001", "供应链合同", BigDecimal.valueOf(500000)),
                buildContract(2L, "CT-2024-002", "技术服务合同", BigDecimal.valueOf(200000))
        );

        when(contractMapper.selectPage(any(), any()))
                .thenReturn(buildMpPage(list, 2L, 1, 10));

        mockMvc.perform(get("/api/biz/contract/page").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list[0].contractName").value("供应链合同"));
    }

    @Test
    @Order(2)
    @DisplayName("合同分页-按status筛选")
    void testPageByStatus() throws Exception {
        List<BizContract> list = Collections.singletonList(
                buildContract(1L, "CT-2024-001", "供应链合同", BigDecimal.valueOf(500000))
        );
        when(contractMapper.selectPage(any(), any())).thenReturn(buildMpPage(list, 1L, 1, 10));

        mockMvc.perform(get("/api/biz/contract/page").param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    // ============ 合同CRUD ============

    @Test
    @Order(3)
    @DisplayName("合同详情")
    void testDetail() throws Exception {
        BizContract c = buildContract(1L, "CT-2024-001", "供应链合同", BigDecimal.valueOf(500000));
        when(contractMapper.selectById(1L)).thenReturn(c);

        mockMvc.perform(get("/api/biz/contract/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.contractNo").value("CT-2024-001"));
    }

    @Test
    @Order(4)
    @DisplayName("新增合同")
    void testAdd() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("contractName", "新合同");
        body.put("contractType", "采购");
        body.put("partyA", "链信科技");
        body.put("partyB", "供应商A");
        body.put("amount", 100000);
        body.put("approvalLevel", 2);

        when(contractMapper.insert(any())).thenReturn(1);

        mockMvc.perform(post("/api/biz/contract")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(5)
    @DisplayName("修改合同")
    void testUpdate() throws Exception {
        BizContract existing = buildContract(1L, "CT-2024-001", "旧合同名", BigDecimal.valueOf(500000));
        when(contractMapper.selectById(1L)).thenReturn(existing);
        when(contractMapper.updateById(any())).thenReturn(1);

        Map<String, Object> body = new HashMap<>();
        body.put("contractName", "新合同名");
        body.put("amount", 600000);

        mockMvc.perform(put("/api/biz/contract/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("删除合同")
    void testDelete() throws Exception {
        when(contractMapper.selectById(1L)).thenReturn(new BizContract());
        when(contractMapper.deleteById(1L)).thenReturn(1);

        mockMvc.perform(delete("/api/biz/contract/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ 审批 ============

    @Test
    @Order(7)
    @DisplayName("审批记录分页")
    void testApprovalList() throws Exception {
        List<BizContractApproval> list = new ArrayList<>();
        BizContractApproval a = new BizContractApproval();
        a.setId(1L); a.setContractId(1L); a.setApproverId(2L);
        a.setComment("同意"); a.setStatus(1);
        list.add(a);

        when(approvalMapper.selectList(any())).thenReturn(list);

        mockMvc.perform(get("/api/biz/contract/approval/list").param("contractId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(1));
    }

    @Test
    @Order(8)
    @DisplayName("审批操作")
    void testApproval() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("contractId", 1);
        body.put("approved", true);
        body.put("opinion", "同意签署");

        when(contractMapper.selectById(1L)).thenReturn(buildContract(1L, "CT-001", "测试", BigDecimal.TEN));
        when(approvalMapper.insert(any())).thenReturn(1);
        when(contractMapper.updateById(any())).thenReturn(1);

        mockMvc.perform(post("/api/biz/contract/approval")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ 边界条件 ============

    @Test
    @Order(9)
    @DisplayName("合同分页-空数据")
    void testPageEmpty() throws Exception {
        when(contractMapper.selectPage(any(), any()))
                .thenReturn(buildMpPage(Collections.emptyList(), 0L, 1, 10));

        mockMvc.perform(get("/api/biz/contract/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    @Order(10)
    @DisplayName("合同新增-缺少必填项")
    void testAddMissingRequired() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("contractName", "");
        when(contractMapper.insert(any())).thenReturn(1);

        mockMvc.perform(post("/api/biz/contract")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    // ============ 审批大额合同 ============

    @Test
    @Order(11)
    @DisplayName("大额合同三级审批")
    void testLargeContractApproval() throws Exception {
        BizContract c = buildContract(1L, "CT-BIG", "大项目合同", BigDecimal.valueOf(10000000));
        c.setApprovalLevel(3);
        c.setCurrentLevel(1);

        when(contractMapper.selectById(1L)).thenReturn(c);
        when(approvalMapper.insert(any())).thenReturn(1);
        when(contractMapper.updateById(any())).thenReturn(1);

        Map<String, Object> body = new HashMap<>();
        body.put("contractId", 1);
        body.put("approved", true);
        body.put("opinion", "初审通过，请上级审批");

        mockMvc.perform(post("/api/biz/contract/approval")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ Helper ============

    private BizContract buildContract(Long id, String no, String name, BigDecimal amount) {
        BizContract c = new BizContract();
        c.setId(id);
        c.setContractNo(no);
        c.setContractName(name);
        c.setContractType("采购");
        c.setPartyA("链信科技");
        c.setPartyB("供应商X");
        c.setAmount(amount);
        c.setStatus(0);
        c.setApprovalLevel(2);
        c.setCurrentLevel(0);
        return c;
    }

    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildMpPage(List<T> records, long total, int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        p.setRecords(records);
        p.setTotal(total);
        return p;
    }
}
