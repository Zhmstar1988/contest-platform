package com.contest.common;

import org.slf4j.MDC;
import java.util.UUID;

public final class TraceUtil {
    private TraceUtil() {}
    public static String newTraceId() { return UUID.randomUUID().toString().replace("-",""); }
    public static void setTraceId(String id) { if (id != null) MDC.put("traceId", id); }
    public static String getTraceId() { return MDC.get("traceId"); }
    public static void clear() { MDC.remove("traceId"); }
}
