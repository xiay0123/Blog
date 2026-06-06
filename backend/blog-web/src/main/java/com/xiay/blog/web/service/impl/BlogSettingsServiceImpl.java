package com.xiay.blog.web.service.impl;

import com.xiay.blog.common.domain.dos.BlogSettingsDO;
import com.xiay.blog.common.domain.mapper.BlogSettingsMapper;
import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.convert.BlogSettingsConvert;
import com.xiay.blog.web.model.vo.blogsettings.FindBlogSettingsDetailRspVO;
import com.xiay.blog.web.service.BlogSettingsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/12 01:22
 * @Description
 */
@Service
@Slf4j
public class BlogSettingsServiceImpl implements BlogSettingsService {

    @Autowired
    private BlogSettingsMapper blogSettingsMapper;

    /**
     * 获取博客设置信息
     *
     * @return
     */
    @Override
    public Response findDetail() {
        // 查询博客设置信息（约定的 ID 为 1）
        BlogSettingsDO blogSettingsDO = blogSettingsMapper.selectById(1L);

        // 如果记录不存在，返回默认空对象，避免前端收到 null
        if (blogSettingsDO == null) {
            return Response.success(FindBlogSettingsDetailRspVO.builder().build());
        }

        // DO 转 VO
        FindBlogSettingsDetailRspVO vo = BlogSettingsConvert.INSTANCE.convertDO2VO(blogSettingsDO);

        return Response.success(vo);
    }
}
