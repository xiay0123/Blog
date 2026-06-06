package com.xiay.blogweb;

import com.xiay.blog.common.domain.dos.UserDO;
import com.xiay.blog.common.domain.mapper.UserMapper;
import com.xiay.blog.web.BlogWebApplication;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest(classes = BlogWebApplication.class)
@Slf4j
class BlogWebApplicationTests {

    @Autowired
    private UserMapper userMapper;

    @Test
    void contextLoads() {
        System.out.println(1);
        log.error("error");
    }

    @Test
    void insertTest() {
        // 构建数据库实体类
        UserDO userDO = UserDO.builder()
                .username("test2")
                .password("123456")
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .isDeleted(false)
                .build();

        userMapper.insert(userDO);
    }

}
