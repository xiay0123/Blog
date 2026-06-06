package com.xiay.blog.admin.model.vo.notice;

import com.xiay.blog.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "查询公告分页数据入参 VO")
public class FindNoticePageListReqVO extends BasePageQuery {

    private String content;

    /**
     * 发布的起始日期
     */
    private LocalDate startDate;

    /**
     * 发布的结束日期
     */
    private LocalDate endDate;

    private Boolean isShow;

}
