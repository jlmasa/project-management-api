package com.jlmasa.pms_backend.common;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import java.io.IOException;



@Component("pmsRequestContextFilter")
public class RequestContextFilter implements Filter {

    private static final ThreadLocal<String[]> CONTEXT = new ThreadLocal<>();
    public static String currentIpAddress() {
        String[] ctx = CONTEXT.get();
        return ctx == null ? null : ctx[0];
    }
    public static String currentUserAgent() {
        String[] ctx = CONTEXT.get();
        return ctx == null ? null : ctx[1];
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest http) {
            CONTEXT.set(new String[] { http.getRemoteAddr(), http.getHeader("User-Agent") });
        }
        try {
            chain.doFilter(request, response);
        } finally {
            CONTEXT.remove();
        }
    }
}