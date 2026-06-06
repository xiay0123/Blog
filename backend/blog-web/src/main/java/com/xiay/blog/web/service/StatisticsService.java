package com.xiay.blog.web.service;

import com.xiay.blog.common.utils.Response;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/24 21:06
 * @Description
 */
public interface StatisticsService {
    /**
     * 获取文章总数、分类总数、标签总数、总访问量统计信息
     * @return
     */
    Response findInfo();
}
