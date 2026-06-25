package com.lx.cross.module.business;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * BizPerformanceController 单元测试
 * 覆盖：业绩分页/新增/修改/删除/看板总览/趋势/分布
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test", "spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BizPerformanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BizPerformanceMapper performanceMapper;

    @MockBean
    private BizPersonnelMapper personnelMapper;

    // ============ 业绩分页 ============

    @Test
    @Order(1)
    @DisplayName("业绩分页-默认")
    void testPageDefault() throws Exception {
        List<BizPerformance> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            BizPerformance p = new BizPerformance();
            p.setId((long) (i + 1));
            p.setPersonnelId(1L);
            p.setAmount(BigDecimal.valueOf(10000 + i * 5000));
            p.setCategory("销售");
            p.setSource("线上");
            list.add(p);
        }
        when(performanceMapper.selectPage(any(), any()))
                .thenReturn(buildPage(list, 93L, 1, 10));

        mockMvc.perform(get("/api/biz/performance/page").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(93));
    }

    @Test
    @Order(2)
    @DisplayName("业绩分页-按人员筛选")
    void testPageByPersonnel() throws Exception {
        when(performanceMapper.selectPage(any(), any()))
                .thenReturn(buildPage(Collections.emptyList(), 6L, 1, 10));

        mockMvc.perform(get("/api/biz/performance/page").param("personnelId", "24"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ 看板总览 ============

    @Test
    @Order(3)
    @DisplayName("看板总览-聚合数据")
    void testOverview() throws Exception {
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("total", BigDecimal.valueOf(2958624.25));
        overview.put("cnt", 93);
        overview.put("monthTotal", BigDecimal.valueOf(371575.85));
        overview.put("monthCnt", 15);

        when(performanceMapper.selectOverview()).thenReturn(overview);

        mockMvc.perform(get("/api/biz/performance/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(2958624.25))
                .andExpect(jsonPath("$.data.cnt").value(93));
    }

    @Test
    @Order(4)
    @DisplayName("看板总览-空数据")
    void testOverviewEmpty() throws Exception {
        Map<String, Object> empty = new LinkedHashMap<>();
        empty.put("total", BigDecimal.ZERO);
        empty.put("cnt", 0);
        empty.put("monthTotal", BigDecimal.ZERO);
        empty.put("monthCnt", 0);
        when(performanceMapper.selectOverview()).thenReturn(empty);

        mockMvc.perform(get("/api/biz/performance/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.cnt").value(0));
    }

    // ============ 趋势分析 ============

    @Test
    @Order(5)
    @DisplayName("趋势-日")
    void testTrendDay() throws Exception {
        when(performanceMapper.selectTrend(anyString(), anyString(), anyString())).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/biz/performance/trend").param("period", "day"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("趋势-月")
    void testTrendMonth() throws Exception {
        when(performanceMapper.selectTrend(anyString(), anyString(), anyString())).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/biz/performance/trend").param("period", "month"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(7)
    @DisplayName("趋势-年")
    void testTrendYear() throws Exception {
        when(performanceMapper.selectTrend(anyString(), anyString(), anyString())).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/biz/performance/trend").param("period", "year"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ 分布统计 ============

    @Test
    @Order(8)
    @DisplayName("分布-分类维度")
    void testDistributionCategory() throws Exception {
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> d1 = new LinkedHashMap<>();
        d1.put("name", "销售业绩"); d1.put("value", BigDecimal.valueOf(150000));
        data.add(d1);

        when(performanceMapper.selectDistribution(anyString(), anyString(), anyString(), anyString())).thenReturn(data);

        mockMvc.perform(get("/api/biz/performance/distribution").param("dimension", "category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(9)
    @DisplayName("分布-来源维度")
    void testDistributionSource() throws Exception {
        when(performanceMapper.selectDistribution(anyString(), anyString(), anyString(), anyString())).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/biz/performance/distribution").param("dimension", "source"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ 业绩CRUD ============

    @Test
    @Order(10)
    @DisplayName("新增业绩")
    void testAdd() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("personnelId", 1);
        body.put("amount", 50000);
        body.put("category", "销售");
        body.put("source", "线上");
        body.put("description", "测试业绩");

        when(performanceMapper.insert(any())).thenReturn(1);

        mockMvc.perform(post("/api/biz/performance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(11)
    @DisplayName("修改业绩")
    void testUpdate() throws Exception {
        BizPerformance p = new BizPerformance();
        p.setId(1L); p.setAmount(BigDecimal.valueOf(50000));
        when(performanceMapper.selectById(1L)).thenReturn(p);
        when(performanceMapper.updateById(any())).thenReturn(1);

        Map<String, Object> body = new HashMap<>();
        body.put("amount", 60000);

        mockMvc.perform(put("/api/biz/performance/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(12)
    @DisplayName("删除业绩")
    void testDelete() throws Exception {
        when(performanceMapper.selectById(1L)).thenReturn(new BizPerformance());
        when(performanceMapper.deleteById(1L)).thenReturn(1);

        mockMvc.perform(delete("/api/biz/performance/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // ============ 画像 ============

    @Test
    @Order(13)
    @DisplayName("画像分页-默认")
    void testPortraitPage() throws Exception {
        when(personnelMapper.selectPage(any(), any()))
                .thenReturn(buildPage(Collections.emptyList(), 48L, 1, 10));

        mockMvc.perform(get("/api/biz/performance/portrait/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(14)
    @DisplayName("画像分页-按人员筛选")
    void testPortraitPageByPersonnel() throws Exception {
        when(personnelMapper.selectPage(any(), any()))
                .thenReturn(buildPage(Collections.emptyList(), 6L, 1, 10));

        mockMvc.perform(get("/api/biz/performance/portrait/page").param("personnelId", "24"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> records, long total, int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        p.setRecords(records);
        p.setTotal(total);
        return p;
    }
}
