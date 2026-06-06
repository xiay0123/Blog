package com.xiay.blog.admin.model.vo.timeline;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 时间轴分页列表响应 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindTimelinePageListRspVO {

    private Long id;
    private String title;
    private String content;
    private LocalDateTime eventTime;
    private LocalDateTime createTime;
}
