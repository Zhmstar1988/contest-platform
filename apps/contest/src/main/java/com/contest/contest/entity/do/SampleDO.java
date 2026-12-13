package com.contest.contest.entity.do;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_contest")
public class SampleDO extends BaseDO {
    private String name;
    private Integer status;
}
