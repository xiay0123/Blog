package com.xiay.blog.web.model.vo.article;

import com.xiay.blog.common.model.BasePageQuery;
import io.swagger.annotations.ApiModel;
import lombok.Builder;
import lombok.Data;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/12 00:31
 * @Description
 */
@Data
@Builder
@ApiModel(value = "首页查询文章分页 VO")
public class FindIndexArticlePageListReqVO extends BasePageQuery {
}
