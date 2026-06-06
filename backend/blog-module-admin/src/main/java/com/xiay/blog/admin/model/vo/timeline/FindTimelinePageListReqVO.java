package com.xiay.blog.admin.model.vo.timeline;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询时间轴分页列表 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询时间轴分页列表 VO")
public class FindTimelinePageListReqVO {

    private Long current;
    private Long size;
}
