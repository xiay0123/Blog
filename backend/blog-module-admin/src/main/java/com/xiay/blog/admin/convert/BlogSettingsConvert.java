package com.xiay.blog.admin.convert;

import com.xiay.blog.admin.model.vo.blogsettings.FindBlogSettingsRspVO;
import com.xiay.blog.admin.model.vo.blogsettings.UpdateBlogSettingsReqVO;
import com.xiay.blog.common.domain.dos.BlogSettingsDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/5 02:51
 * @Description
 */
@Mapper
public interface BlogSettingsConvert {
    /**
     * 初始化 convert 实例
     */
    BlogSettingsConvert INSTANCE = Mappers.getMapper(BlogSettingsConvert.class);

    /**
     * 将 VO 转化为 DO
     * @param bean
     * @return
     */
    BlogSettingsDO convertVO2DO(UpdateBlogSettingsReqVO bean);

    /**
     * 将 DO 转化为 VO
     * @param bean
     * @return
     */
    FindBlogSettingsRspVO convertDO2VO(BlogSettingsDO bean);

}
