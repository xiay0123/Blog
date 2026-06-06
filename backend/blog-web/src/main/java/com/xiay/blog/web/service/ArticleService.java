package com.xiay.blog.web.service;


import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.archive.FindArticleDetailReqVO;
import com.xiay.blog.web.model.vo.article.FindIndexArticlePageListReqVO;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/12 00:34
 * @Description
 */
public interface ArticleService {
    /**
     * 获取首页文章分页数据
     * @param findIndexArticlePageListReqVO
     * @return
     */
    Response findArticlePageList(FindIndexArticlePageListReqVO findIndexArticlePageListReqVO);

    /**
     * 获取文章详情
     * @param findArticleDetailReqVO
     * @return
     */
    Response findArticleDetail(FindArticleDetailReqVO findArticleDetailReqVO);
}
