package com.xiay.blog.admin.service;

import com.xiay.blog.common.utils.Response;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/21 17:31
 * @Description
 */
public interface AdminDashboardService {

    /**
     * 获取仪表盘基础统计信息
     * @return
     */
    Response findDashboardStatistics();

    /**
     * 获取文章发布热点统计信息
     * @return
     */
    Response findDashboardPublishArticleStatistics();

    /**
     * 获取文章最近一周 PV 访问量统计信息
     * @return
     */
    Response findDashboardPVStatistics();
}
