package com.xiay.blog.web.controller;

import com.xiay.blog.common.aspect.ApiOperationLog;
import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.timeline.FindTimelineListReqVO;
import com.xiay.blog.web.service.TimelineService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 时间轴 Controller
 */
@RestController
@Api(tags = "时间轴")
public class TimelineController {

    @Autowired
    private TimelineService timelineService;

    @PostMapping("/timeline/list")
    @ApiOperation(value = "获取时间轴列表")
    @ApiOperationLog(description = "获取时间轴列表")
    public Response findTimelineList(@RequestBody FindTimelineListReqVO findTimelineListReqVO) {
        return timelineService.findTimelineList(findTimelineListReqVO);
    }
}
