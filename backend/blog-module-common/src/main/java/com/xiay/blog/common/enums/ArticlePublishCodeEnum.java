package com.xiay.blog.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum ArticlePublishCodeEnum {

    // ----------- 通用异常状态码 -----------
    YES(true, "已发布"),
    NO(false, "未发布");

    private Boolean value;
    private String description;

}
