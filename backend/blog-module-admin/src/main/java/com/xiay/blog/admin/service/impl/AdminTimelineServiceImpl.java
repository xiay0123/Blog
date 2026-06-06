package com.xiay.blog.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiay.blog.admin.model.vo.timeline.DeleteTimelineReqVO;
import com.xiay.blog.admin.model.vo.timeline.FindTimelinePageListReqVO;
import com.xiay.blog.admin.model.vo.timeline.FindTimelinePageListRspVO;
import com.xiay.blog.admin.model.vo.timeline.PublishTimelineReqVO;
import com.xiay.blog.admin.service.AdminTimelineService;
import com.xiay.blog.common.domain.dos.TimelineDO;
import com.xiay.blog.common.domain.mapper.TimelineMapper;
import com.xiay.blog.common.utils.PageResponse;
import com.xiay.blog.common.utils.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 时间轴 Service 实现
 */
@Service
@Slf4j
public class AdminTimelineServiceImpl implements AdminTimelineService {

    @Autowired
    private TimelineMapper timelineMapper;

    @Override
    public Response publishTimeline(PublishTimelineReqVO publishTimelineReqVO) {
        LocalDateTime eventTime = parseDateTime(publishTimelineReqVO.getEventTime());

        TimelineDO timelineDO = TimelineDO.builder()
                .title(publishTimelineReqVO.getTitle())
                .content(publishTimelineReqVO.getContent())
                .eventTime(eventTime != null ? eventTime : LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        timelineMapper.insert(timelineDO);
        return Response.success();
    }

    /**
     * 解析日期时间字符串，支持多种格式
     */
    private LocalDateTime parseDateTime(String dateStr) {
        if (!StringUtils.hasText(dateStr)) {
            return null;
        }
        try {
            // 处理带时区的格式，如 "2026-06-04T06:31:53.000Z"
            if (dateStr.endsWith("Z")) {
                ZonedDateTime zdt = ZonedDateTime.parse(dateStr, DateTimeFormatter.ISO_INSTANT.withZone(ZoneId.systemDefault()));
                return zdt.toLocalDateTime();
            }
            // 处理带时区偏移的格式，如 "2026-06-04T06:31:53+08:00"
            if (dateStr.contains("+") || (dateStr.lastIndexOf('-') > 10)) {
                ZonedDateTime zdt = ZonedDateTime.parse(dateStr);
                return zdt.toLocalDateTime();
            }
            // 标准 LocalDateTime 格式
            return LocalDateTime.parse(dateStr);
        } catch (Exception e) {
            log.warn("解析日期时间失败: {}", dateStr, e);
            return null;
        }
    }

    @Override
    public Response deleteTimeline(DeleteTimelineReqVO deleteTimelineReqVO) {
        timelineMapper.deleteById(deleteTimelineReqVO.getId());
        return Response.success();
    }

    @Override
    public Response findTimelinePageList(FindTimelinePageListReqVO findTimelinePageListReqVO) {
        Long current = findTimelinePageListReqVO.getCurrent();
        Long size = findTimelinePageListReqVO.getSize();

        Page<TimelineDO> page = new Page<>(current, size);
        Page<TimelineDO> timelineDOPage = timelineMapper.selectPage(page, Wrappers.emptyWrapper());

        List<TimelineDO> timelineDOS = timelineDOPage.getRecords();

        List<FindTimelinePageListRspVO> vos = null;
        if (!CollectionUtils.isEmpty(timelineDOS)) {
            vos = timelineDOS.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
        }

        return PageResponse.success(timelineDOPage, vos);
    }

    private FindTimelinePageListRspVO convertToVO(TimelineDO timelineDO) {
        return FindTimelinePageListRspVO.builder()
                .id(timelineDO.getId())
                .title(timelineDO.getTitle())
                .content(timelineDO.getContent())
                .eventTime(timelineDO.getEventTime())
                .createTime(timelineDO.getCreateTime())
                .build();
    }
}
