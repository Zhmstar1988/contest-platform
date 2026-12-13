package com.contest.ops.entity.do;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_ops")
public class SampleDO extends BaseDO {
    private String name;
    private Integer status;
}
