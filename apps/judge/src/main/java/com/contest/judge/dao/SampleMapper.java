package com.contest.judge.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contest.judge.entity.do.SampleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SampleMapper extends BaseMapper<SampleDO> {}
