package com.xiay.blog.common.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiay.blog.common.domain.dos.TimelineDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 时间轴 Mapper
 */
@Mapper
public interface TimelineMapper extends BaseMapper<TimelineDO> {
}
