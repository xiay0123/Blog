package com.xiay.blog.web.model.vo.article;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/12 00:33
 * @Description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FindIndexArticlePageListRspVO {
    private Long id;
    private String title;
    private LocalDate createDate;
    private String summary;

    /**
     * 是否置顶
     */
    private Boolean isTop;
}
