package com.xiay.blog.admin.controller;

import com.xiay.blog.admin.model.vo.timeline.DeleteTimelineReqVO;
import com.xiay.blog.admin.model.vo.timeline.FindTimelinePageListReqVO;
import com.xiay.blog.admin.model.vo.timeline.PublishTimelineReqVO;
import com.xiay.blog.admin.service.AdminTimelineService;
import com.xiay.blog.common.aspect.ApiOperationLog;
import com.xiay.blog.common.utils.Response;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 时间轴 Controller
 */
@RestController
@RequestMapping("/admin/timeline")
@Api(tags = "Admin 时间轴")
public class AdminTimelineController {

    @Autowired
    private AdminTimelineService adminTimelineService;

    @PostMapping("/publish")
    @ApiOperation(value = "发布时间轴")
    @ApiOperationLog(description = "发布时间轴")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Response publishTimeline(@RequestBody @Valid PublishTimelineReqVO publishTimelineReqVO) {
        return adminTimelineService.publishTimeline(publishTimelineReqVO);
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除时间轴")
    @ApiOperationLog(description = "删除时间轴")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Response deleteTimeline(@RequestBody @Valid DeleteTimelineReqVO deleteTimelineReqVO) {
        return adminTimelineService.deleteTimeline(deleteTimelineReqVO);
    }

    @PostMapping("/list")
    @ApiOperation(value = "获取时间轴分页列表")
    @ApiOperationLog(description = "获取时间轴分页列表")
    public Response findTimelinePageList(@RequestBody FindTimelinePageListReqVO findTimelinePageListReqVO) {
        return adminTimelineService.findTimelinePageList(findTimelinePageListReqVO);
    }
}
