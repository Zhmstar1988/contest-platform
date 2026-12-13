package com.contest.submission.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contest.submission.entity.do.SampleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SampleMapper extends BaseMapper<SampleDO> {}
