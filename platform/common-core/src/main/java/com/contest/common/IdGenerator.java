package com.contest.common;

import org.springframework.stereotype.Component;

@Component
public class IdGenerator {
    private static final SnowflakeIdGenerator gen = new SnowflakeIdGenerator(1, 1);
    public long nextId() { return gen.nextId(); }
    public String nextIdStr() { return String.valueOf(gen.nextId()); }
}
