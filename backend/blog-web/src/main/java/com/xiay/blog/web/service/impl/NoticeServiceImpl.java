package com.xiay.blog.web.service.impl;

import com.xiay.blog.common.domain.dos.NoticeDO;
import com.xiay.blog.common.domain.mapper.NoticeMapper;
import com.xiay.blog.common.utils.Response;
import com.xiay.blog.web.model.vo.notice.FindNoticeInfoRspVO;
import com.xiay.blog.web.service.NoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/10/10 01:33
 * @Description
 */
@Service
@Slf4j
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public Response findNoticeInfo() {
        NoticeDO noticeDO = noticeMapper.selectShow();

        if (Objects.nonNull(noticeDO)) {
            return Response.success(FindNoticeInfoRspVO.builder()
                    .content(noticeDO.getContent())
                    .build());
        }

        return Response.success();
    }
}
