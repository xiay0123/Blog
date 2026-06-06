package com.xiay.blog.admin.event.subscriber;

import com.xiay.blog.admin.event.DeleteArticleEvent;
import com.xiay.blog.search.LuceneHelper;
import com.xiay.blog.search.index.ArticleIndex;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.index.Term;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
public class DeleteArticleSubscriber {

    @Autowired
    private LuceneHelper luceneHelper;

    @Async("threadPoolTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onApplicationEvent(DeleteArticleEvent event) {
        Long articleId = event.getArticleId();

        log.info("==> 文章删除事件消费成功，articleId: {}", articleId);

        Term term = new Term(ArticleIndex.COLUMN_ID, String.valueOf(articleId));

        long count = luceneHelper.deleteDocument(ArticleIndex.NAME, term);

        log.info("==> 删除文章对应 Lucene 文档结束，articleId: {}，受影响行数: {}", articleId, count);
    }
}
