package com.xiay.blog.admin.model.vo.notice;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "添加公告 VO")
public class AddNoticeReqVO {

    @NotBlank(message = "公告内容不能为空")
    @Length(min = 1, max = 460, message = "公告内容字数限制 1 ~ 460 之间")
    private String content;

    @NotNull(message = "是否展示不能为空")
    private Boolean isShow;

}
