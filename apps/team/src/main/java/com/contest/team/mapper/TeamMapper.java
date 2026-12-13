package com.contest.team.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contest.team.entity.TeamDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TeamMapper extends BaseMapper<TeamDO> {
}
