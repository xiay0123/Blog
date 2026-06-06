package com.xiay.blog.admin.service;

import com.xiay.blog.admin.model.vo.notice.*;
import com.xiay.blog.common.utils.Response;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/26 03:33
 * @Description
 */
public interface AdminNoticeService {
    /**
     * 添加公告
     * @param addNoticeReqVO
     * @return
     */
    Response addNotice(AddNoticeReqVO addNoticeReqVO);

    /**
     * 删除公告
     * @param deleteNoticeReqVO
     * @return
     */
    Response deleteNotice(DeleteNoticeReqVO deleteNoticeReqVO);

    Response findNoticePageList(FindNoticePageListReqVO findNoticePageListReqVO);

    Response updateNoticeIsShow(UpdateNoticeIsShowReqVO updateNoticeIsShowReqVO);

    Response updateNotice(UpdateNoticeReqVO updateNoticeReqVO);
}