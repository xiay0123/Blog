package com.xiay.blog.search.query;

import com.xiay.blog.search.index.ArticleIndex;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.store.RAMDirectory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class ArticleSearchQueryBuilderTest {

    @Test
    void mixedLatinChineseTitleCanBeFoundByExactTitleAndPartialTerms() throws Exception {
        try (Analyzer analyzer = new SmartChineseAnalyzer(); RAMDirectory directory = new RAMDirectory()) {
            Document document = new Document();
            document.add(new StringField(ArticleIndex.COLUMN_ID, "1", Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_TITLE, "OpenClaw启动步骤", Field.Store.YES));
            document.add(new StringField(ArticleIndex.COLUMN_TITLE_LOWER, "openclaw启动步骤", Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_SUMMARY, "OpenClaw 服务部署记录", Field.Store.YES));
            document.add(new TextField(ArticleIndex.COLUMN_CONTENT, "本文记录 OpenClaw 在 Windows 上的启动步骤", Field.Store.YES));

            try (IndexWriter writer = new IndexWriter(directory, new IndexWriterConfig(analyzer))) {
                writer.addDocument(document);
                writer.commit();
            }

            try (DirectoryReader reader = DirectoryReader.open(directory)) {
                IndexSearcher searcher = new IndexSearcher(reader);
                assertThat(totalHits(searcher, ArticleSearchQueryBuilder.build("OpenClaw启动步骤", analyzer))).isGreaterThan(0);
                assertThat(totalHits(searcher, ArticleSearchQueryBuilder.build("OpenClaw", analyzer))).isGreaterThan(0);
                assertThat(totalHits(searcher, ArticleSearchQueryBuilder.build("openclaw", analyzer))).isGreaterThan(0);
                assertThat(totalHits(searcher, ArticleSearchQueryBuilder.build("启动步骤", analyzer))).isGreaterThan(0);
            }
        }
    }

    @Test
    void specialCharactersDoNotBreakQueryBuilding() {
        try (Analyzer analyzer = new SmartChineseAnalyzer()) {
            assertThatCode(() -> ArticleSearchQueryBuilder.build("C++", analyzer)).doesNotThrowAnyException();
            assertThatCode(() -> ArticleSearchQueryBuilder.build("foo:bar", analyzer)).doesNotThrowAnyException();
            assertThatCode(() -> ArticleSearchQueryBuilder.build("部署/启动", analyzer)).doesNotThrowAnyException();
        }
    }

    private long totalHits(IndexSearcher searcher, Query query) throws Exception {
        return searcher.search(query, 10).totalHits.value;
    }
}
