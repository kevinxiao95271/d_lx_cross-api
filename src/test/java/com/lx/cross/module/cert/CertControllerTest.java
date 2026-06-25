package com.lx.cross.module.cert;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.cert.entity.*;
import com.lx.cross.module.cert.mapper.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CertControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @MockBean private CertTypeMapper certTypeMapper;
    @MockBean private CertRecordMapper certRecordMapper;
    @MockBean private CertAttachmentMapper attachmentMapper;
    @MockBean private JwtUtil jwtUtil;

    // ========== 证照类型 ==========
    @Test @DisplayName("类型列表") void testTypeList() throws Exception {
        CertType t = new CertType(); t.setId(1L); t.setTypeName("身份证"); t.setTypeCode("ID_CARD");
        when(certTypeMapper.selectList(any())).thenReturn(Collections.singletonList(t));
        mockMvc.perform(get("/api/cert/type/list")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.length()").value(1));
    }
    @Test @DisplayName("类型列表-空") void testTypeListEmpty() throws Exception {
        when(certTypeMapper.selectList(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/cert/type/list")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("类型分页") void testTypePage() throws Exception {
        CertType t = new CertType(); t.setId(1L); t.setTypeName("营业执照");
        when(certTypeMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(t),1L));
        mockMvc.perform(get("/api/cert/type/page")).andExpect(jsonPath("$.code").value(200));
    }

    // ========== 证照记录 ==========
    private CertRecord buildRecord(Long id, String holder, String no) {
        CertRecord r = new CertRecord(); r.setId(id); r.setHolderName(holder); r.setCertNo(no); r.setCertTypeId(1L); r.setUserId(1L); return r;
    }

    @Test @DisplayName("记录分页-默认") void testRecordPageDefault() throws Exception {
        when(certRecordMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildRecord(1L,"张三","3201")),1L));
        mockMvc.perform(get("/api/cert/record/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));
    }
    @Test @DisplayName("记录分页-按userId+类型筛选") void testRecordPageFiltered() throws Exception {
        when(certRecordMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildRecord(1L,"李四","4401")),1L));
        mockMvc.perform(get("/api/cert/record/page").param("userId","1").param("certTypeId","2")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("记录分页-无结果") void testRecordPageEmpty() throws Exception {
        when(certRecordMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/cert/record/page").param("page","999")).andExpect(jsonPath("$.data.total").value(0));
    }
    @Test @DisplayName("记录详情") void testRecordGetById() throws Exception {
        when(certRecordMapper.selectById(1L)).thenReturn(buildRecord(1L,"王五","1101"));
        mockMvc.perform(get("/api/cert/record/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("记录详情-不存在") void testRecordGetByIdNotFound() throws Exception {
        when(certRecordMapper.selectById(999L)).thenReturn(null);
        mockMvc.perform(get("/api/cert/record/999")).andExpect(jsonPath("$.code").isNumber());
    }
    @Test @DisplayName("新增记录") void testRecordAdd() throws Exception {
        when(certRecordMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/cert/record").contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(new HashMap<String,Object>(){{put("holderName","测试");put("certNo","3201");put("certTypeId",1);put("userId",1);}})))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("修改记录") void testRecordUpdate() throws Exception {
        when(certRecordMapper.selectById(1L)).thenReturn(buildRecord(1L,"旧名","3201"));
        when(certRecordMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/cert/record/1").contentType(MediaType.APPLICATION_JSON).content("{\"holderName\":\"新名\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("删除记录") void testRecordDelete() throws Exception {
        when(certRecordMapper.selectById(1L)).thenReturn(buildRecord(1L,"x","1"));
        when(certRecordMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/cert/record/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ========== 参数化：分页边界值 ==========
    static Stream<Arguments> pageBoundary() {
        return Stream.of(Arguments.of("1","10","标准"),Arguments.of("1","1","最小"),Arguments.of("1","100","大页"),Arguments.of("0","10","零页码"),Arguments.of("1","0","零size"));
    }
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("pageBoundary")
    @DisplayName("分页边界值参数化")
    void testPageBoundary(String page, String size, String desc) throws Exception {
        when(certRecordMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/cert/record/page").param("page",page).param("size",size)).andExpect(jsonPath("$.code").value(200));
    }

    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(r); p.setTotal(t); return p;
    }
}
