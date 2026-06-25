package com.lx.cross.module.code;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.code.controller.CodeFileController;
import com.lx.cross.module.code.entity.CodeFile;
import com.lx.cross.module.code.mapper.CodeFileMapper;
import com.lx.cross.module.code.service.CodeFileService;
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
class CodeFileControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @MockBean private CodeFileMapper codeFileMapper;
    @MockBean private CodeFileService codeFileService;
    @MockBean private JwtUtil jwtUtil;

    private CodeFile buildFile(Long id, String name, Integer status) {
        CodeFile f = new CodeFile(); f.setId(id); f.setFileName(name); f.setEncryptStatus(status); f.setUserId(1L); return f;
    }

    @Test @DisplayName("分页-默认参数") void testPageDefault() throws Exception {
        when(codeFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildFile(1L,"App.java",1)),1L));
        mockMvc.perform(get("/api/code/file/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));
    }
    @Test @DisplayName("分页-按加密状态筛选") void testPageByEncryptStatus() throws Exception {
        when(codeFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildFile(1L,"Lib.java",2)),1L));
        mockMvc.perform(get("/api/code/file/page").param("encryptStatus","2")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页-无数据") void testPageEmpty() throws Exception {
        when(codeFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/code/file/page")).andExpect(jsonPath("$.data.total").value(0));
    }
    @Test @DisplayName("查询详情") void testGetById() throws Exception {
        when(codeFileMapper.selectById(1L)).thenReturn(buildFile(1L,"Test.java",2));
        mockMvc.perform(get("/api/code/file/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("查询详情-不存在") void testGetByIdNotFound() throws Exception {
        when(codeFileMapper.selectById(999L)).thenReturn(null);
        mockMvc.perform(get("/api/code/file/999")).andExpect(jsonPath("$.code").isNumber());
    }
    @Test @DisplayName("删除") void testDelete() throws Exception {
        when(codeFileMapper.selectById(1L)).thenReturn(buildFile(1L,"x.java",1));
        when(codeFileMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/code/file/1")).andExpect(jsonPath("$.code").value(200));
    }

    @SuppressWarnings("unchecked")
    private com.baomidou.mybatisplus.extension.plugins.pagination.Page<CodeFile> buildPage(List<CodeFile> r, long t) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<CodeFile> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(r); p.setTotal(t); return p;
    }
}
