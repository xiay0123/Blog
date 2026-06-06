package com.xiay.blog.web.service;

import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.timeline.FindTimelineListReqVO;

/**
 * 时间轴 Service
 */
public interface TimelineService {

    Response findTimelineList(FindTimelineListReqVO findTimelineListReqVO);
}
