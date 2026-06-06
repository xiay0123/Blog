package com.xiay.blog.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 数据库表结构自动初始化器
 * 服务重启时自动创建缺失的表和字段
 */
@Slf4j
@Order(1)
@Component
public class DatabaseSchemaInitializer implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 表结构定义：表名 -> 字段定义列表
     * 每个字段定义：[字段名, 字段类型, 约束]
     */
    private static final Map<String, List<String[]>> TABLE_SCHEMAS = new LinkedHashMap<>();

    static {
        // t_article
        TABLE_SCHEMAS.put("t_article", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"title", "varchar(120) NOT NULL DEFAULT ''", ""},
                new String[]{"cover", "varchar(120) NOT NULL DEFAULT ''", ""},
                new String[]{"summary", "varchar(160) NULL DEFAULT ''", ""},
                new String[]{"create_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"update_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"is_deleted", "tinyint(4) NOT NULL DEFAULT 0", ""},
                new String[]{"read_num", "int(10) UNSIGNED NOT NULL DEFAULT 1", ""},
                new String[]{"weight", "int(10) UNSIGNED NOT NULL DEFAULT 0", ""},
                new String[]{"is_publish", "tinyint(4) NOT NULL DEFAULT 1", ""},
                new String[]{"type", "tinyint(4) NOT NULL DEFAULT 1", ""}
        ));

        // t_article_content
        TABLE_SCHEMAS.put("t_article_content", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"article_id", "bigint(20) NOT NULL", ""},
                new String[]{"content", "text NULL", ""}
        ));

        // t_blog_settings
        TABLE_SCHEMAS.put("t_blog_settings", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"logo", "varchar(120) NOT NULL DEFAULT ''", ""},
                new String[]{"name", "varchar(60) NOT NULL DEFAULT ''", ""},
                new String[]{"author", "varchar(20) NOT NULL DEFAULT ''", ""},
                new String[]{"introduction", "varchar(120) NOT NULL DEFAULT ''", ""},
                new String[]{"avatar", "varchar(120) NOT NULL DEFAULT ''", ""},
                new String[]{"github_homepage", "varchar(60) NOT NULL DEFAULT ''", ""},
                new String[]{"csdn_homepage", "varchar(60) NOT NULL DEFAULT ''", ""},
                new String[]{"gitee_homepage", "varchar(60) NOT NULL DEFAULT ''", ""},
                new String[]{"zhihu_homepage", "varchar(60) NOT NULL DEFAULT ''", ""},
                new String[]{"mail", "varchar(60) NULL DEFAULT ''", ""}
        ));

        // t_notice
        TABLE_SCHEMAS.put("t_notice", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"content", "varchar(460) NOT NULL DEFAULT ''", ""},
                new String[]{"is_show", "tinyint(4) NOT NULL DEFAULT 0", ""},
                new String[]{"create_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"update_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"is_deleted", "tinyint(4) NOT NULL DEFAULT 0", ""}
        ));

        // t_statistics_article_pv
        TABLE_SCHEMAS.put("t_statistics_article_pv", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"pv_date", "date NOT NULL", ""},
                new String[]{"pv_count", "bigint(20) UNSIGNED NOT NULL", ""},
                new String[]{"create_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"update_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""}
        ));

        // t_user
        TABLE_SCHEMAS.put("t_user", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"username", "varchar(60) NOT NULL", ""},
                new String[]{"password", "varchar(60) NOT NULL", ""},
                new String[]{"create_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"update_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"is_deleted", "tinyint(4) NOT NULL DEFAULT 0", ""}
        ));

        // t_user_role
        TABLE_SCHEMAS.put("t_user_role", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"username", "varchar(60) NOT NULL", ""},
                new String[]{"role", "varchar(60) NOT NULL", ""},
                new String[]{"create_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""}
        ));

        // t_timeline
        TABLE_SCHEMAS.put("t_timeline", Arrays.asList(
                new String[]{"id", "bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT", "PRIMARY KEY"},
                new String[]{"title", "varchar(120) NOT NULL DEFAULT ''", ""},
                new String[]{"content", "text NULL", ""},
                new String[]{"event_time", "datetime NULL DEFAULT NULL", ""},
                new String[]{"create_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"update_time", "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP", ""},
                new String[]{"is_deleted", "tinyint(4) NOT NULL DEFAULT 0", ""}
        ));
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("==> 开始检查数据库表结构...");
        int createdTables = 0;
        int addedColumns = 0;

        for (Map.Entry<String, List<String[]>> entry : TABLE_SCHEMAS.entrySet()) {
            String tableName = entry.getKey();
            List<String[]> columns = entry.getValue();

            if (!tableExists(tableName)) {
                createTable(tableName, columns);
                createdTables++;
            } else {
                addedColumns += checkAndAddColumns(tableName, columns);
            }
        }

        // 添加索引
        ensureIndexes();

        log.info("==> 数据库表结构检查完成: 创建表 {} 个, 新增字段 {} 个", createdTables, addedColumns);
    }

    /**
     * 检查表是否存在
     */
    private boolean tableExists(String tableName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查表 {} 是否存在时出错: {}", tableName, e.getMessage());
            return false;
        }
    }

    /**
     * 检查字段是否存在
     */
    private boolean columnExists(String tableName, String columnName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, columnName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("检查字段 {}.{} 是否存在时出错: {}", tableName, columnName, e.getMessage());
            return false;
        }
    }

    /**
     * 创建表
     */
    private void createTable(String tableName, List<String[]> columns) {
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE IF NOT EXISTS `").append(tableName).append("` (");

        List<String> primaryKeys = new ArrayList<>();
        List<String> columnDefs = new ArrayList<>();

        for (String[] col : columns) {
            String colName = col[0];
            String colType = col[1];
            String constraint = col[2];

            columnDefs.add("`" + colName + "` " + colType);

            if ("PRIMARY KEY".equalsIgnoreCase(constraint)) {
                primaryKeys.add("`" + colName + "`");
            }
        }

        sb.append(String.join(", ", columnDefs));

        if (!primaryKeys.isEmpty()) {
            sb.append(", PRIMARY KEY (").append(String.join(", ", primaryKeys)).append(")");
        }

        sb.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC");

        try {
            jdbcTemplate.execute(sb.toString());
            log.info("==> 创建表 {} 成功", tableName);
        } catch (Exception e) {
            log.error("==> 创建表 {} 失败: {}", tableName, e.getMessage());
        }
    }

    /**
     * 检查并添加缺失的字段
     */
    private int checkAndAddColumns(String tableName, List<String[]> columns) {
        int added = 0;

        // 找到第一个字段（跳过 id，因为它是主键）
        // ALTER TABLE ADD COLUMN 需要指定位置
        String previousColumn = null;

        for (int i = 0; i < columns.size(); i++) {
            String[] col = columns.get(i);
            String colName = col[0];
            String colType = col[1];

            if (!columnExists(tableName, colName)) {
                addColumn(tableName, colName, colType, previousColumn);
                added++;
            }

            previousColumn = colName;
        }

        return added;
    }

    /**
     * 添加字段
     */
    private void addColumn(String tableName, String columnName, String columnType, String afterColumn) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALTER TABLE `").append(tableName).append("` ADD COLUMN `")
                .append(columnName).append("` ").append(columnType);

        if (afterColumn != null) {
            sb.append(" AFTER `").append(afterColumn).append("`");
        } else {
            sb.append(" FIRST");
        }

        try {
            jdbcTemplate.execute(sb.toString());
            log.info("==> 表 {} 添加字段 {} 成功", tableName, columnName);
        } catch (Exception e) {
            log.error("==> 表 {} 添加字段 {} 失败: {}", tableName, columnName, e.getMessage());
        }
    }

    /**
     * 确保必要的索引存在
     */
    private void ensureIndexes() {
        // t_article 索引
        ensureIndex("t_article", "idx_create_time", "create_time", false);

        // t_article_content 索引
        ensureIndex("t_article_content", "idx_article_id", "article_id", false);

        // t_statistics_article_pv 唯一索引
        ensureIndex("t_statistics_article_pv", "uk_pv_date", "pv_date", true);

        // t_user 索引
        ensureIndex("t_user", "idx_create_time", "create_time", false);
        ensureIndex("t_user", "idx_username", "username", false);

        // t_user_role 索引
        ensureIndex("t_user_role", "idx_username", "username", false);

        // t_timeline 索引
        ensureIndex("t_timeline", "idx_event_time", "event_time", false);
        ensureIndex("t_timeline", "idx_create_time", "create_time", false);
    }

    /**
     * 确保索引存在
     */
    private void ensureIndex(String tableName, String indexName, String columnName, boolean unique) {
        if (!tableExists(tableName)) {
            return;
        }

        try {
            String sql = "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND INDEX_NAME = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, indexName);

            if (count == null || count == 0) {
                String createIndexSql;
                if (unique) {
                    createIndexSql = "CREATE UNIQUE INDEX `" + indexName + "` ON `" + tableName + "` (`" + columnName + "`)";
                } else {
                    createIndexSql = "CREATE INDEX `" + indexName + "` ON `" + tableName + "` (`" + columnName + "`)";
                }
                jdbcTemplate.execute(createIndexSql);
                log.info("==> 表 {} 创建索引 {} 成功", tableName, indexName);
            }
        } catch (Exception e) {
            log.warn("==> 表 {} 创建索引 {} 时出错: {}", tableName, indexName, e.getMessage());
        }
    }
}
