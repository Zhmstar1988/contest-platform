package com.contest.notification.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SampleDO extends BaseDO {
    private String name;
    private Integer status;
}