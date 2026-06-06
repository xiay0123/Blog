package com.xiay.blog.admin.service;

import com.xiay.blog.admin.model.vo.timeline.DeleteTimelineReqVO;
import com.xiay.blog.admin.model.vo.timeline.FindTimelinePageListReqVO;
import com.xiay.blog.admin.model.vo.timeline.PublishTimelineReqVO;
import com.xiay.blog.common.utils.Response;

/**
 * 时间轴 Service
 */
public interface AdminTimelineService {

    Response publishTimeline(PublishTimelineReqVO publishTimelineReqVO);

    Response deleteTimeline(DeleteTimelineReqVO deleteTimelineReqVO);

    Response findTimelinePageList(FindTimelinePageListReqVO findTimelinePageListReqVO);
}
