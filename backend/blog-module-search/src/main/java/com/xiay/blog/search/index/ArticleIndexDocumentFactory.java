package com.xiay.blog.search.index;

import com.xiay.blog.common.constant.Constants;
import com.xiay.blog.common.domain.dos.ArticleContentDO;
import com.xiay.blog.common.domain.dos.ArticleDO;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.springframework.stereotype.Component;

@Component
public class ArticleIndexDocumentFactory {

    public Document create(ArticleDO articleDO, ArticleContentDO articleContentDO) {
        Document document = new Document();
        document.add(new StringField(ArticleIndex.COLUMN_ID, String.valueOf(articleDO.getId()), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_TITLE, safe(articleDO.getTitle()), Field.Store.YES));
        document.add(new StringField(ArticleIndex.COLUMN_TITLE_LOWER, safe(articleDO.getTitle()).toLowerCase(), Field.Store.YES));
        document.add(new StringField(ArticleIndex.COLUMN_COVER, safe(articleDO.getCover()), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_SUMMARY, safe(articleDO.getSummary()), Field.Store.YES));
        document.add(new TextField(ArticleIndex.COLUMN_CONTENT, articleContentDO == null ? "" : safe(articleContentDO.getContent()), Field.Store.YES));
        document.add(new StringField(ArticleIndex.COLUMN_CREATE_TIME, Constants.DATE_TIME_FORMATTER.format(articleDO.getCreateTime()), Field.Store.YES));
        return document;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
