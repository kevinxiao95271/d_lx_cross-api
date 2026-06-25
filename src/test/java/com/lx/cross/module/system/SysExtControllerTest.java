package com.lx.cross.module.system;

import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.system.entity.*;
import com.lx.cross.module.system.mapper.*;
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
class SysExtControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private SysFileMapper sysFileMapper;
    @MockBean private ApiKeyMapper apiKeyMapper;
    @MockBean private JwtUtil jwtUtil;

    // ========== 文件管理 ==========
    @Test @DisplayName("文件分页") void testFilePage() throws Exception {
        SysFile f = new SysFile(); f.setId(1L); f.setFileName("test.txt");
        when(sysFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(f),1L));
        mockMvc.perform(get("/api/sys/file/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("文件分页-空") void testFilePageEmpty() throws Exception {
        when(sysFileMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/sys/file/page")).andExpect(jsonPath("$.data.total").value(0));
    }
    @Test @DisplayName("文件详情") void testFileGetById() throws Exception {
        SysFile f = new SysFile(); f.setId(1L); f.setFileName("test.txt");
        when(sysFileMapper.selectById(1L)).thenReturn(f);
        mockMvc.perform(get("/api/sys/file/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("文件删除") void testFileDelete() throws Exception {
        SysFile f = new SysFile(); f.setId(1L);
        when(sysFileMapper.selectById(1L)).thenReturn(f);
        when(sysFileMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/sys/file/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ========== API密钥管理 ==========
    @Test @DisplayName("API密钥分页") void testApiKeyPage() throws Exception {
        ApiKey k = new ApiKey(); k.setId(1L); k.setKeyName("App1");
        when(apiKeyMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(k),1L));
        mockMvc.perform(get("/api/sys/apikey/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("API密钥分页-空") void testApiKeyPageEmpty() throws Exception {
        when(apiKeyMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/sys/apikey/page")).andExpect(jsonPath("$.data.total").value(0));
    }

    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(r); p.setTotal(t); return p;
    }
}
