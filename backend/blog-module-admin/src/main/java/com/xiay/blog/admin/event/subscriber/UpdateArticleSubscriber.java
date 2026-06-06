package com.xiay.blog.admin.event.subscriber;

import com.xiay.blog.admin.event.UpdateArticleEvent;
import com.xiay.blog.common.domain.dos.ArticleContentDO;
import com.xiay.blog.common.domain.dos.ArticleDO;
import com.xiay.blog.common.domain.mapper.ArticleContentMapper;
import com.xiay.blog.common.domain.mapper.ArticleMapper;
import com.xiay.blog.search.LuceneHelper;
import com.xiay.blog.search.index.ArticleIndex;
import com.xiay.blog.search.index.ArticleIndexDocumentFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.Term;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
public class UpdateArticleSubscriber {

    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleContentMapper articleContentMapper;
    @Autowired
    private ArticleIndexDocumentFactory articleIndexDocumentFactory;

    @Async("threadPoolTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onApplicationEvent(UpdateArticleEvent event) {
        Long articleId = event.getArticleId();

        log.info("==> 文章更新事件消费成功，articleId: {}", articleId);

        ArticleDO articleDO = articleMapper.selectById(articleId);
        Term term = new Term(ArticleIndex.COLUMN_ID, String.valueOf(articleId));
        if (articleDO == null || Boolean.TRUE.equals(articleDO.getIsDeleted()) || !Boolean.TRUE.equals(articleDO.getIsPublish())) {
            long count = luceneHelper.deleteDocument(ArticleIndex.NAME, term);
            log.info("==> 文章不可发布检索，已移除 Lucene 文档，articleId: {}，受影响行数: {}", articleId, count);
            return;
        }

        ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(articleId);
        Document document = articleIndexDocumentFactory.create(articleDO, articleContentDO);
        long count = luceneHelper.updateDocument(ArticleIndex.NAME, document, term);

        log.info("==> 更新文章对应 Lucene 文档结束，articleId: {}，受影响行数: {}", articleId, count);
    }
}
