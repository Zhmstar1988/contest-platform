package com.contest.starter;

import com.contest.common.ContestContext;
import com.contest.common.ContestHeader;
import com.contest.common.TraceUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class GlobalFilterConfiguration {

    @Component
    public static class TraceFilter implements Filter {
        @Override
        public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                throws IOException, ServletException {
            HttpServletRequest r = (HttpServletRequest) req;
            String tid = r.getHeader(ContestHeader.X_TRACE_ID);
            if (tid == null || tid.isEmpty()) tid = TraceUtil.newTraceId();
            TraceUtil.setTraceId(tid);
            try { chain.doFilter(req, res); } finally { TraceUtil.clear(); }
        }
    }

    @Component
    public static class ContestContextFilter implements Filter {
        @Override
        public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
                throws IOException, ServletException {
            HttpServletRequest r = (HttpServletRequest) req;
            ContestContext ctx = new ContestContext();
            String uid = r.getHeader(ContestHeader.X_USER_ID);
            if (uid != null && !uid.isEmpty()) {
                try { ctx.setUserId(Long.parseLong(uid)); } catch (NumberFormatException ignored) {}
            }
            ctx.setRole(r.getHeader(ContestHeader.X_USER_ROLE));
            ctx.setGrayTag(r.getHeader(ContestHeader.X_GRAY_TAG));
            ctx.setSourceIp(r.getRemoteAddr());
            ctx.setTraceId(TraceUtil.getTraceId());
            ContestContext.set(ctx);
            try { chain.doFilter(req, res); } finally { ContestContext.clear(); }
        }
    }
}
