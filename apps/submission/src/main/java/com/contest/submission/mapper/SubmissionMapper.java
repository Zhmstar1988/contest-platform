package com.contest.submission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contest.submission.entity.SubmissionDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SubmissionMapper extends BaseMapper<SubmissionDO> {
}
