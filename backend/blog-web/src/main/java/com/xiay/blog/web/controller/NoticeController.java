package com.xiay.blog.web.controller;

import com.xiay.blog.common.aspect.ApiOperationLog;
import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.service.NoticeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/10/10 01:31
 * @Description
 */
@RestController
@RequestMapping("/notice")
@Api(tags = "公告")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @PostMapping("/info")
    @ApiOperation(value = "获取公告信息")
    @ApiOperationLog(description = "获取公告信息")
    public Response findNoticeInfo() {
        return noticeService.findNoticeInfo();
    }


}
