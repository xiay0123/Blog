package com.xiay.blog.search.index;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/25 02:52
 * @Description
 */
public interface ArticleIndex {
    /**
     * 索引名称
     */
    String NAME = "article";

    // --------------------- 文档字段 ---------------------
    String COLUMN_ID = "id";

    String COLUMN_TITLE = "title";

    String COLUMN_COVER = "cover";

    String COLUMN_SUMMARY = "summary";

    String COLUMN_CONTENT = "content";

    String COLUMN_CREATE_TIME = "createTime";

    String COLUMN_TITLE_LOWER = "titleLower";
}