package com.lx.cross.module.video;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.video.entity.*;
import com.lx.cross.module.video.mapper.*;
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
class VideoFileControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @MockBean private VideoFileMapper videoFileMapper;
    @MockBean private VideoTranscodeRecordMapper transcodeMapper;
    @MockBean private JwtUtil jwtUtil;

    private VideoFile build(Long id, String name, Integer status) {
        VideoFile v = new VideoFile(); v.setId(id); v.setFileName(name); v.setStatus(status); v.setUserId(1L); return v;
    }

    @Test @DisplayName("分页-默认") void testPageDefault() throws Exception {
        when(videoFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(build(1L,"demo.mp4",1)),1L));
        mockMvc.perform(get("/api/video/file/page")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(1));
    }
    @Test @DisplayName("分页-按userId筛选") void testPageByUser() throws Exception {
        when(videoFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(build(1L,"test.avi",2)),1L));
        mockMvc.perform(get("/api/video/file/page").param("userId","1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页-按status筛选") void testPageByStatus() throws Exception {
        when(videoFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/video/file/page").param("status","0")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("分页-边界值空数据") void testPageEmpty() throws Exception {
        when(videoFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/video/file/page").param("page","99")).andExpect(jsonPath("$.data.total").value(0));
    }
    @Test @DisplayName("详情") void testGetById() throws Exception {
        when(videoFileMapper.selectById(1L)).thenReturn(build(1L,"vid.mp4",1));
        mockMvc.perform(get("/api/video/file/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("详情-不存在") void testGetByIdNotFound() throws Exception {
        when(videoFileMapper.selectById(999L)).thenReturn(null);
        mockMvc.perform(get("/api/video/file/999")).andExpect(jsonPath("$.code").isNumber());
    }
    @Test @DisplayName("删除") void testDelete() throws Exception {
        when(videoFileMapper.selectById(1L)).thenReturn(build(1L,"x.mp4",1));
        when(videoFileMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/video/file/1")).andExpect(jsonPath("$.code").value(200));
    }

    @SuppressWarnings("unchecked")
    private com.baomidou.mybatisplus.extension.plugins.pagination.Page<VideoFile> buildPage(List<VideoFile> r, long t) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<VideoFile> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(r); p.setTotal(t); return p;
    }
}
