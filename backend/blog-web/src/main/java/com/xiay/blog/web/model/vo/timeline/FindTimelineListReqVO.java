package com.xiay.blog.web.model.vo.timeline;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询时间轴列表 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询时间轴列表 VO")
public class FindTimelineListReqVO {

    private Long current;
    private Long size;
}
