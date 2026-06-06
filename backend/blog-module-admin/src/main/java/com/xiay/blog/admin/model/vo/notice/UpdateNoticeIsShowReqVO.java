package com.xiay.blog.admin.model.vo.notice;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "修改公告展示状态 VO")
public class UpdateNoticeIsShowReqVO {

    @NotNull(message = "公告 ID 不能为空")
    private Long id;

    @NotNull(message = "公告状态不能为空")
    private Boolean isShow;

}
