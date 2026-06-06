package com.xiay.blog.admin.model.vo.timeline;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 删除时间轴 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "删除时间轴 VO")
public class DeleteTimelineReqVO {

    @NotNull(message = "ID 不能为空")
    private Long id;
}
