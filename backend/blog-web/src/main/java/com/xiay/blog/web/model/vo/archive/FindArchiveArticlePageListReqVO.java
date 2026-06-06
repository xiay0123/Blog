package com.xiay.blog.web.model.vo.archive;

import com.xiay.blog.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.Builder;
import lombok.Data;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/19 00:07
 * @Description
 */
@Data
@Builder
@ApiModel(value = "文章归档分页 VO")
public class FindArchiveArticlePageListReqVO extends BasePageQuery {
}
