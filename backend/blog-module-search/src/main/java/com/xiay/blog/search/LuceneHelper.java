package com.xiay.blog.search;

import com.google.common.collect.Lists;
import com.xiay.blog.search.config.LuceneProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/25 03:01
 * @Description
 */
@Component
@Slf4j
public class LuceneHelper {

    @Autowired
    private LuceneProperties properties;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchPageResult {
        private long total;
        private List<Document> documents;
    }

    /**
     * 创建索引
     * @param index 索引名称
     * @param documents 文档
     */
    public void createIndex(String index, List<Document> documents) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;

            File dir = new File(indexDir);

            // 判断索引目录是否存在
            if (dir.exists()) {
                // 删除目录中的内容
                FileUtils.cleanDirectory(dir);
            } else {
                // 若不存在，则创建目录
                FileUtils.forceMkdir(dir);
            }

            try (Directory directory = FSDirectory.open(Paths.get(indexDir));
                 Analyzer analyzer = new SmartChineseAnalyzer();
                 IndexWriter writer = new IndexWriter(directory, new IndexWriterConfig(analyzer))) {

                documents.forEach(document -> {
                    try {
                        writer.addDocument(document);
                    } catch (Exception e) {
                        log.error("添加 Lucene 文档错误: ", e);
                    }
                });

                writer.commit();
            }
        } catch (Exception e) {
            log.error("创建 Lucene 索引失败: ", e);
        }
    }

    /**
     * 关键词搜索, 查询总数据量
     * @param index 索引目录
     * @param word 查询关键词
     * @param columns 需要搜索的字段
     * @return
     */
    public long searchTotal(String index, String word, String[] columns) {
        return searchPage(index, word, columns, null, 1, 1).getTotal();
    }

    /**
     * 关键词搜索
     * @param index 索引名称
     * @param word 查询关键词
     * @param columns 被搜索的字段
     * @param current 当前页
     * @param size 每页数据量
     * @return
     */
    public List<Document> search(String index, String word, String[] columns, int current, int size) {
        return searchPage(index, word, columns, null, current, size).getDocuments();
    }

    /**
     * 关键词分页搜索，一次读取 total 和当前页文档，避免同一次请求重复打开索引。
     */
    public SearchPageResult searchPage(String index, String word, String[] columns, Map<String, Float> boosts, int current, int size) {
        List<Document> documents = Lists.newArrayList();
        if (word == null || word.trim().isEmpty()) {
            return new SearchPageResult(0, documents);
        }

        try (Analyzer analyzer = new SmartChineseAnalyzer()) {
            QueryParser parser = boosts == null || boosts.isEmpty()
                    ? new MultiFieldQueryParser(columns, analyzer)
                    : new MultiFieldQueryParser(columns, analyzer, boosts);
            Query query = parser.parse(QueryParser.escape(word.trim()));
            return searchPage(index, query, current, size);
        } catch (Exception e) {
            log.error("查询 Lucene 错误: ", e);
            return new SearchPageResult(0, documents);
        }
    }

    public SearchPageResult searchPage(String index, Query query, int current, int size) {
        List<Document> documents = Lists.newArrayList();
        if (query == null) {
            return new SearchPageResult(0, documents);
        }

        try {
            String indexDir = properties.getIndexDir() + File.separator + index;
            File dir = new File(indexDir);
            if (!dir.exists()) {
                return new SearchPageResult(0, documents);
            }

            try (Directory directory = FSDirectory.open(Paths.get(indexDir));
                 IndexReader reader = DirectoryReader.open(directory)) {
                IndexSearcher searcher = new IndexSearcher(reader);

                int safeCurrent = Math.max(current, 1);
                int safeSize = Math.max(size, 1);
                int limit = Math.max(safeCurrent * safeSize, safeSize);
                TopDocs topDocs = searcher.search(query, limit);

                ScoreDoc[] scoreDocs = topDocs.scoreDocs;
                int start = (safeCurrent - 1) * safeSize;
                int end = Math.min(start + safeSize, scoreDocs.length);

                for (int i = start; i < end; i++) {
                    documents.add(searcher.doc(scoreDocs[i].doc));
                }

                return new SearchPageResult(topDocs.totalHits.value, documents);
            }
        } catch (Exception e) {
            log.error("查询 Lucene 错误: ", e);
            return new SearchPageResult(0, documents);
        }
    }

    /**
     * 添加文档
     * @param index 索引名称
     * @param document 新的文档
     * @return
     */
    public long addDocument(String index, Document document) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;
            FileUtils.forceMkdir(new File(indexDir));

            try (Directory dir = FSDirectory.open(Paths.get(indexDir));
                 Analyzer analyzer = new SmartChineseAnalyzer();
                 IndexWriter writer = new IndexWriter(dir, new IndexWriterConfig(analyzer))) {
                long count = writer.addDocument(document);
                writer.commit();
                return count;
            }
        } catch (Exception e) {
            log.error("添加 Lucene 文档失败: ", e);
            return 0;
        }
    }

    /**
     * 删除文档
     * @param index 索引名称
     * @param condition 删除条件
     */
    public long deleteDocument(String index, Term condition) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;
            FileUtils.forceMkdir(new File(indexDir));

            try (Directory directory = FSDirectory.open(Paths.get(indexDir));
                 Analyzer analyzer = new SmartChineseAnalyzer();
                 IndexWriter writer = new IndexWriter(directory, new IndexWriterConfig(analyzer))) {
                long count = writer.deleteDocuments(condition);
                writer.commit();
                return count;
            }
        } catch (Exception e) {
            log.error("删除 Lucene 文档错误: ", e);
            return 0;
        }
    }

    /**
     * 更新文档
     * @param index 索引名称
     * @param document 文档
     * @param condition 条件
     * @return
     */
    public long updateDocument(String index, Document document, Term condition) {
        try {
            String indexDir = properties.getIndexDir() + File.separator + index;
            FileUtils.forceMkdir(new File(indexDir));

            try (Directory directory = FSDirectory.open(Paths.get(indexDir));
                 Analyzer analyzer = new SmartChineseAnalyzer();
                 IndexWriter writer = new IndexWriter(directory, new IndexWriterConfig(analyzer))) {
                long count = writer.updateDocument(condition, document);
                writer.commit();
                return count;
            }
        } catch (Exception e) {
            log.error("更新 Lucene 文档错误: ", e);
            return 0;
        }
    }
}
