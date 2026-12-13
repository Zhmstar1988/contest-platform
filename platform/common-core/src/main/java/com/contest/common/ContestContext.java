package com.contest.common;

import lombok.Data;

@Data
public class ContestContext {
    private Long userId;
    private String username;
    private String role;           // admin/teacher/student/contestant/judge
    private Long contestId;
    private String trackId;
    private String grayTag;        // canary / stable
    private String traceId;
    private String sourceIp;
    private String userAgent;

    private static final ThreadLocal<ContestContext> HOLDER = new ThreadLocal<>();

    public static ContestContext get() { return HOLDER.get(); }
    public static void set(ContestContext ctx) { HOLDER.set(ctx); }
    public static void clear() { HOLDER.remove(); }

    public static Long currentUserId() { ContestContext c = get(); return c == null ? null : c.userId; }
    public static String currentRole() { ContestContext c = get(); return c == null ? null : c.role; }
}
