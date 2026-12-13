package com.contest.gateway.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contest.gateway.entity.do.SampleDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SampleMapper extends BaseMapper<SampleDO> {}
