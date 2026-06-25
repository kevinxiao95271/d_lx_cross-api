package com.lx.cross.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 自动初始化数据库表（OCR等新模块）
 */
@Slf4j
@Component
public class InitSchemaRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void init() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS ocr_task (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "user_id BIGINT COMMENT '用户ID'," +
                "file_url VARCHAR(500) COMMENT '文件路径'," +
                "ocr_type VARCHAR(50) DEFAULT 'ID_CARD' COMMENT 'OCR类型'," +
                "original_text TEXT COMMENT '原始识别文本'," +
                "parsed_json TEXT COMMENT '解析后JSON'," +
                "status TINYINT DEFAULT 0 COMMENT '0处理中 1成功 2失败'," +
                "fail_reason VARCHAR(255) COMMENT '失败原因'," +
                "cost_time BIGINT COMMENT '耗时ms'," +
                "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") COMMENT='OCR识别任务'");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS ocr_result (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "task_id BIGINT COMMENT '任务ID'," +
                "field_name VARCHAR(100) COMMENT '字段名'," +
                "field_label VARCHAR(100) COMMENT '字段标签'," +
                "field_value TEXT COMMENT '识别值'," +
                "confidence DOUBLE DEFAULT 0 COMMENT '置信度'," +
                "position_x INT COMMENT '位置X'," +
                "position_y INT COMMENT '位置Y'," +
                "position_w INT COMMENT '宽度'," +
                "position_h INT COMMENT '高度'," +
                "create_time DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ") COMMENT='OCR识别结果'");

            Integer cnt = jdbcTemplate.queryForObject("SELECT count(*) FROM sys_menu WHERE path='/ocr'", Integer.class);
            if (cnt == null || cnt == 0) {
                jdbcTemplate.update("INSERT INTO sys_menu (parent_id, `name`, path, perms, type, sort, icon, visible) VALUES (0, 'OCR识别', '/ocr', 'ocr:query', 1, 170, 'scan', 1)");
                long mid = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
                jdbcTemplate.update("INSERT INTO sys_menu (parent_id, `name`, path, perms, type, sort) VALUES (?, 'OCR任务分页', '/ocr/task', 'ocr:task:query', 2, 1)", mid);
                jdbcTemplate.update("INSERT INTO sys_menu (parent_id, `name`, path, perms, type, sort) VALUES (?, 'OCR识别上传', '/ocr/recognize', 'ocr:recognize', 2, 2)", mid);
                jdbcTemplate.update("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (1,?),(2,?)", mid, mid);
                log.info("[Schema] OCR菜单已创建 mid={}", mid);
            }
            log.info("[Schema] OCR tables & menus initialized");

            Integer nc = jdbcTemplate.queryForObject("SELECT count(*) FROM sys_menu WHERE path='/notification'", Integer.class);
            if (nc == null || nc == 0) {
                jdbcTemplate.update("INSERT INTO sys_menu (parent_id, `name`, path, perms, type, sort, icon, visible) VALUES (0, '消息通知', '/notification', 'notification:query', 1, 180, 'bell', 1)");
                long nmid = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
                jdbcTemplate.update("INSERT INTO sys_menu (parent_id, `name`, path, perms, type, sort) VALUES (?, '通知列表', '/notification/list', 'notification:list', 2, 1)", nmid);
                jdbcTemplate.update("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (1,?),(2,?),(3,?)", nmid, nmid, nmid);
                log.info("[Schema] 通知菜单已创建 mid={}", nmid);
            }
            log.info("[Schema] All tables & menus initialized");
        } catch (Exception e) {
            log.error("[Schema] Init tables failed: {}", e.getMessage());
        }
    }
}
