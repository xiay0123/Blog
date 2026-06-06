package com.xiay.blog.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiay.blog.common.domain.dos.TimelineDO;
import com.xiay.blog.common.domain.mapper.TimelineMapper;
import com.xiay.blog.common.utils.PageResponse;
import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.timeline.FindTimelineListReqVO;
import com.xiay.blog.web.model.vo.timeline.FindTimelineListRspVO;
import com.xiay.blog.web.service.TimelineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 时间轴 Service 实现
 */
@Service
@Slf4j
public class TimelineServiceImpl implements TimelineService {

    @Autowired
    private TimelineMapper timelineMapper;

    @Override
    public Response findTimelineList(FindTimelineListReqVO req) {
        Long current = req.getCurrent() != null ? req.getCurrent() : 1L;
        Long size = req.getSize() != null ? req.getSize() : 20L;

        Page<TimelineDO> page = new Page<>(current, size);
        LambdaQueryWrapper<TimelineDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(TimelineDO::getEventTime);

        Page<TimelineDO> result = timelineMapper.selectPage(page, wrapper);

        List<FindTimelineListRspVO> vos = result.getRecords().stream()
                .map(d -> FindTimelineListRspVO.builder()
                        .id(d.getId())
                        .title(d.getTitle())
                        .content(d.getContent())
                        .eventTime(d.getEventTime())
                        .build())
                .collect(Collectors.toList());

        log.info("==> 查询时间轴列表, total: {}, records: {}", result.getTotal(), vos.size());

        return PageResponse.success(result, vos);
    }
}
