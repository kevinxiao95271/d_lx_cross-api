package com.lx.cross.module.business;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.module.business.entity.BizPersonnel;
import com.lx.cross.module.business.mapper.BizPersonnelMapper;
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
 * BizPersonnelController 单元测试
 */
@SpringBootTest(properties = {"spring.datasource.url=jdbc:mysql://localhost:3306/test", "spring.main.allow-bean-definition-overriding=true"})
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BizPersonnelControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private BizPersonnelMapper personnelMapper;

    @Test @Order(1) @DisplayName("人员分页-默认")
    void testPageDefault() throws Exception {
        when(personnelMapper.selectPage(any(), any())).thenReturn(buildPage(buildList(), 11L, 1, 10));
        mockMvc.perform(get("/api/biz/personnel/page")).andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.total").value(11));
    }

    @Test @Order(2) @DisplayName("人员分页-按部门筛选")
    void testPageByDept() throws Exception {
        when(personnelMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(), 5L, 1, 10));
        mockMvc.perform(get("/api/biz/personnel/page").param("department", "技术部")).andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(3) @DisplayName("人员详情")
    void testDetail() throws Exception {
        BizPersonnel p = buildPersonnel(1L, "张伟", "技术部", "工程师");
        when(personnelMapper.selectById(1L)).thenReturn(p);
        mockMvc.perform(get("/api/biz/personnel/1")).andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("张伟"));
    }

    @Test @Order(4) @DisplayName("新增人员")
    void testAdd() throws Exception {
        when(personnelMapper.insert(any())).thenReturn(1);
        Map<String,String> b = new HashMap<>();
        b.put("name","新员工");b.put("department","研发部");b.put("position","开发");
        b.put("phone","13800000001");b.put("email","new@lx.com");
        mockMvc.perform(post("/api/biz/personnel").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(b))).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(5) @DisplayName("修改人员")
    void testUpdate() throws Exception {
        when(personnelMapper.selectById(1L)).thenReturn(buildPersonnel(1L,"张伟","技术部","工程师"));
        when(personnelMapper.updateById(any())).thenReturn(1);
        Map<String,String> b = new HashMap<>();b.put("name","张伟_改名");
        mockMvc.perform(put("/api/biz/personnel/1").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(b))).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(6) @DisplayName("删除人员")
    void testDelete() throws Exception {
        when(personnelMapper.selectById(1L)).thenReturn(new BizPersonnel());
        when(personnelMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/biz/personnel/1")).andExpect(jsonPath("$.code").value(200));
    }

    @Test @Order(7) @DisplayName("人员列表-全部")
    void testList() throws Exception {
        when(personnelMapper.selectList(any())).thenReturn(buildList());
        mockMvc.perform(get("/api/biz/personnel/list")).andExpect(jsonPath("$.code").value(200));
    }

    private BizPersonnel buildPersonnel(Long id, String name, String dept, String pos) {
        BizPersonnel p = new BizPersonnel(); p.setId(id); p.setName(name); p.setDepartment(dept); p.setPosition(pos); p.setStatus(1); return p;
    }
    private List<BizPersonnel> buildList() {
        return Arrays.asList(buildPersonnel(1L,"张伟","技术部","工程师"),buildPersonnel(2L,"李娜","技术部","架构师"),buildPersonnel(3L,"王强","销售部","经理"));
    }
    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> records, long total, int page, int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        p.setRecords(records); p.setTotal(total); return p;
    }
}
