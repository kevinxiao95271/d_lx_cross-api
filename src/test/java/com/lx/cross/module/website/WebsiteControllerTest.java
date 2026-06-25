package com.lx.cross.module.website;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lx.cross.common.JwtUtil;
import com.lx.cross.module.website.entity.*;
import com.lx.cross.module.website.mapper.*;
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
class WebsiteControllerTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper om;
    @MockBean private WebsiteThemeMapper themeMapper;
    @MockBean private WebsiteSiteMapper siteMapper;
    @MockBean private WebsitePageMapper pageMapper;
    @MockBean private WebsiteArticleMapper articleMapper;
    @MockBean private JwtUtil jwtUtil;

    // ========== 主题 ==========
    @Test @DisplayName("主题列表-有数据") void testThemeList() throws Exception {
        WebsiteTheme t = new WebsiteTheme(); t.setId(1L); t.setThemeName("默认主题");
        when(themeMapper.selectList(any())).thenReturn(Collections.singletonList(t));
        mockMvc.perform(get("/api/website/theme/list")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.length()").value(1));
    }
    @Test @DisplayName("主题列表-空") void testThemeListEmpty() throws Exception {
        when(themeMapper.selectList(any())).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/website/theme/list")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("新增主题") void testThemeAdd() throws Exception {
        when(themeMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/website/theme").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"商务蓝\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }

    // ========== 站点 ==========
    private WebsiteSite buildSite(Long id, String name) {
        WebsiteSite s = new WebsiteSite(); s.setId(id); s.setSiteName(name); s.setThemeId(1L); return s;
    }
    @Test @DisplayName("站点分页") void testSitePage() throws Exception {
        when(siteMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildSite(1L,"官网")),1L));
        mockMvc.perform(get("/api/website/site/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("站点列表") void testSiteList() throws Exception {
        when(siteMapper.selectList(any())).thenReturn(Arrays.asList(buildSite(1L,"官网"),buildSite(2L,"子站")));
        mockMvc.perform(get("/api/website/site/list")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.length()").value(2));
    }
    @Test @DisplayName("站点详情") void testSiteGetById() throws Exception {
        when(siteMapper.selectById(1L)).thenReturn(buildSite(1L,"官网"));
        mockMvc.perform(get("/api/website/site/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("新增站点") void testSiteAdd() throws Exception {
        when(siteMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/website/site").contentType(MediaType.APPLICATION_JSON).content("{\"siteName\":\"新站\",\"themeId\":1}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("修改站点") void testSiteUpdate() throws Exception {
        when(siteMapper.selectById(1L)).thenReturn(buildSite(1L,"旧名"));
        when(siteMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/website/site/1").contentType(MediaType.APPLICATION_JSON).content("{\"siteName\":\"新名\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("删除站点") void testSiteDelete() throws Exception {
        when(siteMapper.selectById(1L)).thenReturn(buildSite(1L,"x"));
        when(siteMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/website/site/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ========== 页面 ==========
    private WebsitePage buildPage(Long id, String title, Long siteId) {
        WebsitePage p = new WebsitePage(); p.setId(id); p.setPageName(title); p.setSiteId(siteId); return p;
    }
    @Test @DisplayName("页面分页") void testPagePage() throws Exception {
        when(pageMapper.selectPage(any(), any())).thenReturn(buildPage(Arrays.asList(buildPage(1L,"首页",1L)),1L));
        mockMvc.perform(get("/api/website/page/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("页面列表-按站点") void testPageListBySite() throws Exception {
        when(pageMapper.selectList(any())).thenReturn(Arrays.asList(buildPage(1L,"首页",1L),buildPage(2L,"关于",1L)));
        mockMvc.perform(get("/api/website/page/list").param("siteId","1")).andExpect(jsonPath("$.code").value(200)).andExpect(jsonPath("$.data.length()").value(2));
    }
    @Test @DisplayName("页面列表-按站点+模板") void testPageListBySiteAndTemplate() throws Exception {
        when(pageMapper.selectList(any())).thenReturn(Arrays.asList(buildPage(1L,"首页",1L)));
        mockMvc.perform(get("/api/website/page/list").param("siteId","1").param("template","home")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("页面详情") void testPageGetById() throws Exception {
        when(pageMapper.selectById(1L)).thenReturn(buildPage(1L,"首页",1L));
        mockMvc.perform(get("/api/website/page/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("新增页面") void testPageAdd() throws Exception {
        when(pageMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/website/page").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"产品\",\"siteId\":1,\"template\":\"default\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("删除页面") void testPageDelete() throws Exception {
        when(pageMapper.selectById(1L)).thenReturn(buildPage(1L,"x",1L));
        when(pageMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/website/page/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ========== 文章 ==========
    private WebsiteArticle buildArticle(Long id, String title) {
        WebsiteArticle a = new WebsiteArticle(); a.setId(id); a.setTitle(title); a.setSiteId(1L); return a;
    }
    @Test @DisplayName("文章分页") void testArticlePage() throws Exception {
        when(articleMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildArticle(1L,"新闻")),1L));
        mockMvc.perform(get("/api/website/article/page")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("文章分页-按siteId+category") void testArticlePageFiltered() throws Exception {
        when(articleMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.singletonList(buildArticle(1L,"新闻")),1L));
        mockMvc.perform(get("/api/website/article/page").param("siteId","1").param("category","news")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("文章详情") void testArticleGetById() throws Exception {
        when(articleMapper.selectById(1L)).thenReturn(buildArticle(1L,"新闻"));
        mockMvc.perform(get("/api/website/article/1")).andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("新增文章") void testArticleAdd() throws Exception {
        when(articleMapper.insert(any())).thenReturn(1);
        mockMvc.perform(post("/api/website/article").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"新文章\",\"siteId\":1,\"category\":\"news\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("修改文章") void testArticleUpdate() throws Exception {
        when(articleMapper.selectById(1L)).thenReturn(buildArticle(1L,"旧标题"));
        when(articleMapper.updateById(any())).thenReturn(1);
        mockMvc.perform(put("/api/website/article/1").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"新标题\"}"))
                .andExpect(jsonPath("$.code").value(200));
    }
    @Test @DisplayName("删除文章") void testArticleDelete() throws Exception {
        when(articleMapper.selectById(1L)).thenReturn(buildArticle(1L,"x"));
        when(articleMapper.deleteById(1L)).thenReturn(1);
        mockMvc.perform(delete("/api/website/article/1")).andExpect(jsonPath("$.code").value(200));
    }

    // ========== 参数化分页边界值 ==========
    static Stream<Arguments> pageBoundary() {
        return Stream.of(Arguments.of("1","10","标准"),Arguments.of("1","1","最小"),Arguments.of("0","10","零页码"),Arguments.of("-1","10","负数页码"));
    }
    @ParameterizedTest(name = "[{index}] 站点分页-{2}")
    @MethodSource("pageBoundary")
    @DisplayName("站点分页边界值参数化")
    void testSitePageBoundary(String page, String size, String desc) throws Exception {
        when(siteMapper.selectPage(any(), any())).thenReturn(buildPage(Collections.emptyList(),0L));
        mockMvc.perform(get("/api/website/site/page").param("page",page).param("size",size)).andExpect(jsonPath("$.code").value(200));
    }

    @SuppressWarnings("unchecked")
    private <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> buildPage(List<T> r, long t) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> p = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1,10);
        p.setRecords(r); p.setTotal(t); return p;
    }
}
