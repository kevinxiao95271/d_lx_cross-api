package com.lx.cross.module.ocr;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.ocr.entity.*;
import com.lx.cross.module.ocr.mapper.*;
import com.lx.cross.module.ocr.service.OcrService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OcrControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @MockBean private OcrTaskMapper ocrTaskMapper;
    @MockBean private OcrResultMapper ocrResultMapper;
    @MockBean private OcrService ocrService;
    @MockBean private JwtUtil jwtUtil;

    private OcrTask buildTask(Long id, Integer status, String type) {
        OcrTask t = new OcrTask(); t.setId(id); t.setStatus(status); t.setOcrType(type); t.setUserId(1L); return t;
    }
    private OcrResult buildResult(Long id, Long taskId) {
        OcrResult r = new OcrResult(); r.setId(id); r.setTaskId(taskId); return r;
    }

    @Test @DisplayName("任务分页-默认") void testTaskPage() throws Exception {
        when(ocrTaskMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildTask(1L,1,"ID_CARD")),1L));
        mockMvc.perform(get("/api/ocr/task/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("任务分页-空数据") void testTaskPageEmpty() throws Exception {
        when(ocrTaskMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/ocr/task/page")).andExpect(jsonPath("$.data.total").value(0));
    }
    @Test @DisplayName("任务详情") void testTaskGetById() throws Exception {
        when(ocrTaskMapper.selectById(1L)).thenReturn(buildTask(1L,2,"BIZ_LICENSE"));
        mockMvc.perform(get("/api/ocr/task/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("任务详情-不存在") void testTaskGetByIdNotFound() throws Exception {
        when(ocrTaskMapper.selectById(999L)).thenReturn(null);
        mockMvc.perform(get("/api/ocr/task/999")).andExpect(jsonPath("$.code").isNumber());
    }
    @Test @DisplayName("结果查询") void testResultByTaskId() throws Exception {
        when(ocrResultMapper.selectOne(any())).thenReturn(buildResult(1L,1L));
        mockMvc.perform(get("/api/ocr/result/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("结果查询-无结果") void testResultNotFound() throws Exception {
        when(ocrResultMapper.selectOne(any())).thenReturn(null);
        mockMvc.perform(get("/api/ocr/result/999")).andExpect(jsonPath("$.code").isNumber());
    }

    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(r); p.setTotal(t); return p;
    }
}
