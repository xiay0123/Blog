package com.xiay.blog.search.runner;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.xiay.blog.common.domain.dos.ArticleContentDO;
import com.xiay.blog.common.domain.dos.ArticleDO;
import com.xiay.blog.common.domain.mapper.ArticleContentMapper;
import com.xiay.blog.common.domain.mapper.ArticleMapper;
import com.xiay.blog.search.LuceneHelper;
import com.xiay.blog.search.config.LuceneProperties;
import com.xiay.blog.search.index.ArticleIndex;
import com.xiay.blog.search.index.ArticleIndexDocumentFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/25 02:46
 * @Description
 */
@Component
@Slf4j
public class InitLuceneIndexRunner implements CommandLineRunner {
    @Autowired
    private LuceneProperties luceneProperties;
    @Autowired
    private LuceneHelper luceneHelper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private ArticleContentMapper articleContentMapper;
    @Autowired
    private ArticleIndexDocumentFactory articleIndexDocumentFactory;

    @Override
    public void run(String... args) throws Exception {
        log.info("==> 开始初始化 Lucene 索引...");

        // 若配置文件中未配置索引存放目录，日志提示错误信息
        if (StringUtils.isBlank(luceneProperties.getIndexDir())) {
            log.error("==> 未指定 Lucene 索引存放位置，需在 application.yml 文件中添加路径配置...");
            return;
        }

        // 只为前台可见文章创建索引，避免草稿或下架内容被搜索到
        List<ArticleDO> articleDOS = articleMapper.selectList(Wrappers.<ArticleDO>lambdaQuery()
                .eq(ArticleDO::getIsPublish, true)
                .eq(ArticleDO::getIsDeleted, false));

        if (articleDOS.isEmpty()) {
            log.info("==> 暂无已发布文章，创建空 Lucene 索引...");
            luceneHelper.createIndex(ArticleIndex.NAME, Lists.newArrayList());
            return;
        }

        List<Document> documents = Lists.newArrayList();
        articleDOS.forEach(articleDO -> {
            Long articleId = articleDO.getId();
            ArticleContentDO articleContentDO = articleContentMapper.selectByArticleId(articleId);
            documents.add(articleIndexDocumentFactory.create(articleDO, articleContentDO));
        });

        // 创建索引
        luceneHelper.createIndex(ArticleIndex.NAME, documents);

        log.info("==> 结束初始化 Lucene 索引...");
    }
}
