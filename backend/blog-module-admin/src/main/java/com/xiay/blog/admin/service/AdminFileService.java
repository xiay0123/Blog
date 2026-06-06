package com.xiay.blog.admin.service;

import com.xiay.blog.common.utils.Response;
import org.springframework.web.multipart.MultipartFile;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/5 01:59
 * @Description
 */
public interface AdminFileService {
    /**
     * 上传文件
     * @param file
     * @return
     */
    Response uploadFile(MultipartFile file);
}
