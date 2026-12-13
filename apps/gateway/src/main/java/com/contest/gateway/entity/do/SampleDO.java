package com.contest.gateway.entity.do;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_gateway")
public class SampleDO extends BaseDO {
    private String name;
    private Integer status;
}
