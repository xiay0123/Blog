package com.xiay.blog.web.service.impl;

import com.google.common.collect.Lists;
import com.xiay.blog.common.domain.dos.ArticleContentDO;
import com.xiay.blog.common.domain.dos.ArticleDO;
import com.xiay.blog.common.domain.mapper.ArticleContentMapper;
import com.xiay.blog.common.domain.mapper.ArticleMapper;
import com.xiay.blog.common.utils.PageResponse;
import com.xiay.blog.common.utils.Response;
import com.xiay.blog.search.LuceneHelper;
import com.xiay.blog.search.index.ArticleIndex;
import com.xiay.blog.search.query.ArticleSearchQueryBuilder;
import com.xiay.blog.web.model.vo.search.SearchArticlePageListReqVO;
import com.xiay.blog.web.model.vo.search.SearchArticlePageListRspVO;
import com.xiay.blog.web.service.SearchService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.search.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/25 03:27
 * @Description
 */
@Service
@Slf4j
public class SearchServiceImpl implements SearchService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final String MATCH_TITLE = "TITLE";
    private static final String MATCH_SUMMARY = "SUMMARY";
    private static final String MATCH_CONTENT = "CONTENT";

    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleContentMapper articleContentMapper;

    @Override
    public Response searchArticlePageList(SearchArticlePageListReqVO searchArticlePageListReqVO) {
        int current = normalizeCurrent(searchArticlePageListReqVO.getCurrent());
        int size = normalizeSize(searchArticlePageListReqVO.getSize());
        String word = StringUtils.trimToEmpty(searchArticlePageListReqVO.getWord());
        if (StringUtils.isBlank(word)) {
            return PageResponse.success(0, current, size, Lists.newArrayList());
        }

        Map<Long, SearchArticlePageListRspVO> merged = new LinkedHashMap<>();
        long total = 0L;
        try (Analyzer analyzer = new SmartChineseAnalyzer()) {
            Query query = ArticleSearchQueryBuilder.build(word, analyzer);
            LuceneHelper.SearchPageResult result = luceneHelper.searchPage(ArticleIndex.NAME, query, current, size);
            total = result.getTotal();
            for (Document document : result.getDocuments()) {
                SearchArticlePageListRspVO vo = toRspVO(document, word);
                merged.put(vo.getId(), vo);
            }
        } catch (Exception e) {
            log.error("搜索 Lucene 错误，准备使用数据库兜底: ", e);
        }

        if (merged.size() < size) {
            List<ArticleDO> fallbackArticles = articleMapper.selectPublishedSearchFallback(word, Math.max(size * 2, 10));
            if (!fallbackArticles.isEmpty() && total == 0L) {
                log.warn("Lucene 未返回结果，数据库兜底找到 {} 篇文章，keyword: {}", fallbackArticles.size(), word);
            }
            for (ArticleDO articleDO : fallbackArticles) {
                if (merged.size() >= size) {
                    break;
                }
                merged.putIfAbsent(articleDO.getId(), toFallbackRspVO(articleDO, word));
            }
            total = Math.max(total, merged.size());
        }

        return PageResponse.success(total, current, size, Lists.newArrayList(merged.values()));
    }

    private int normalizeCurrent(Long current) {
        if (current == null || current < 1) {
            return 1;
        }
        return Math.toIntExact(current);
    }

    private int normalizeSize(Long size) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(Math.toIntExact(size), MAX_PAGE_SIZE);
    }

    private SearchArticlePageListRspVO toRspVO(Document document, String word) {
        String title = StringUtils.defaultString(document.get(ArticleIndex.COLUMN_TITLE));
        String summary = StringUtils.defaultString(document.get(ArticleIndex.COLUMN_SUMMARY));
        String content = StringUtils.defaultString(document.get(ArticleIndex.COLUMN_CONTENT));
        String matchedField = matchedField(title, summary, content, word);

        return SearchArticlePageListRspVO.builder()
                .id(Long.valueOf(document.get(ArticleIndex.COLUMN_ID)))
                .title(highlight(title, word))
                .summary(highlight(summary, word))
                .contentSnippet(MATCH_CONTENT.equals(matchedField) ? highlight(snippet(content, word), word) : null)
                .matchedField(matchedField)
                .cover(document.get(ArticleIndex.COLUMN_COVER))
                .createDate(document.get(ArticleIndex.COLUMN_CREATE_TIME))
                .build();
    }

    private SearchArticlePageListRspVO toFallbackRspVO(ArticleDO articleDO, String word) {
        ArticleContentDO contentDO = articleContentMapper.selectByArticleId(articleDO.getId());
        String title = StringUtils.defaultString(articleDO.getTitle());
        String summary = StringUtils.defaultString(articleDO.getSummary());
        String content = contentDO == null ? "" : StringUtils.defaultString(contentDO.getContent());
        String matchedField = matchedField(title, summary, content, word);

        return SearchArticlePageListRspVO.builder()
                .id(articleDO.getId())
                .title(highlight(title, word))
                .summary(highlight(summary, word))
                .contentSnippet(MATCH_CONTENT.equals(matchedField) ? highlight(snippet(content, word), word) : null)
                .matchedField(matchedField)
                .cover(articleDO.getCover())
                .createDate(articleDO.getCreateTime() == null ? null : articleDO.getCreateTime().toString())
                .build();
    }

    private String matchedField(String title, String summary, String content, String word) {
        if (containsIgnoreCase(title, word)) {
            return MATCH_TITLE;
        }
        if (containsIgnoreCase(summary, word)) {
            return MATCH_SUMMARY;
        }
        return MATCH_CONTENT;
    }

    private String snippet(String content, String word) {
        if (StringUtils.isBlank(content)) {
            return "";
        }
        String lowerContent = content.toLowerCase();
        String lowerWord = word.toLowerCase();
        int index = lowerContent.indexOf(lowerWord);
        if (index < 0) {
            return content.length() <= 120 ? content : content.substring(0, 120);
        }
        int start = Math.max(0, index - 45);
        int end = Math.min(content.length(), index + word.length() + 75);
        return (start > 0 ? "..." : "") + content.substring(start, end) + (end < content.length() ? "..." : "");
    }

    private boolean containsIgnoreCase(String text, String word) {
        return StringUtils.containsIgnoreCase(StringUtils.defaultString(text), word);
    }

    private String highlight(String text, String word) {
        String safeText = escapeHtml(text);
        if (StringUtils.isBlank(word)) {
            return safeText;
        }
        String escapedWord = escapeHtml(word);
        if (StringUtils.isBlank(escapedWord)) {
            return safeText;
        }
        return replaceIgnoreCase(safeText, escapedWord, "<mark>" + escapedWord + "</mark>");
    }

    private String replaceIgnoreCase(String text, String search, String replacement) {
        String lowerText = text.toLowerCase();
        String lowerSearch = search.toLowerCase();
        StringBuilder builder = new StringBuilder();
        int from = 0;
        int index;
        while ((index = lowerText.indexOf(lowerSearch, from)) >= 0) {
            builder.append(text, from, index).append(replacement);
            from = index + search.length();
        }
        builder.append(text.substring(from));
        return builder.toString();
    }

    private String escapeHtml(String text) {
        return StringEscapeUtils.escapeHtml4(StringUtils.defaultString(text));
    }
}
