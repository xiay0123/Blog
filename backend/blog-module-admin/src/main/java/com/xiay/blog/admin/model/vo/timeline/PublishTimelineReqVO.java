package com.xiay.blog.admin.model.vo.timeline;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 发布时间轴 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "发布时间轴 VO")
public class PublishTimelineReqVO {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    /**
     * 事件发生时间（ISO格式字符串）
     */
    private String eventTime;
}
