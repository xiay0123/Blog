package com.xiay.blog.web.service;

import com.xiay.blog.common.utils.Response;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/12 01:22
 * @Description
 */
public interface BlogSettingsService {
    /**
     * 获取博客设置信息
     * @return
     */
    Response findDetail();
}
