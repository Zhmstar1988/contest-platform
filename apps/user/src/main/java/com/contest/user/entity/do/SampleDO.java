package com.contest.user.entity.do;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sample_user")
public class SampleDO extends BaseDO {
    private String name;
    private Integer status;
}
