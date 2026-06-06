package com.xiay.blog.web.service;

import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.search.SearchArticlePageListReqVO;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/25 03:26
 * @Description
 */
public interface SearchService {

    /**
     * 关键词分页搜索
     * @param searchArticlePageListReqVO
     * @return
     */
    Response searchArticlePageList(SearchArticlePageListReqVO searchArticlePageListReqVO);
}
