package com.xiay.blog.web.model.vo.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/25 03:25
 * @Description
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SearchArticlePageListRspVO {
    /**
     * 文章 ID
     */
    private Long id;
    /**
     * 封面
     */
    private String cover;
    /**
     * 标题
     */
    private String title;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 正文命中片段
     */
    private String contentSnippet;
    /**
     * 命中字段
     */
    private String matchedField;
    /**
     * 发布日期
     */
    private String createDate;
}
