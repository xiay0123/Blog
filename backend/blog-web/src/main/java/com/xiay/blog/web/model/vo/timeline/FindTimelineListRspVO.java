package com.xiay.blog.web.model.vo.timeline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 时间轴列表响应 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindTimelineListRspVO {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime eventTime;
}
