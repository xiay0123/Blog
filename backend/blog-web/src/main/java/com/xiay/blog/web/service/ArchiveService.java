package com.xiay.blog.web.service;

import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.archive.FindArchiveArticlePageListReqVO;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/19 00:19
 * @Description
 */
public interface ArchiveService {
    /**
     * 获取文章归档分页数据
     * @param findArchiveArticlePageListReqVO
     * @return
     */
    Response findArchivePageList(FindArchiveArticlePageListReqVO findArchiveArticlePageListReqVO);
}
