package com.rental.backend.interceptor;

import com.rental.backend.common.UserContext;
import com.rental.backend.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 */
@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);
    private final JwtUtils jwtUtils;

    public AuthenticationInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true; // 放行非 Controller 请求（如静态资源）
        }

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");

        if (isPublicEndpoint(request)) {
            return true;
        }

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            throw new com.rental.backend.exception.BusinessException(401, "未登录或登录已失效");
        }

        String token = authHeader.substring(7);
        try {
            Long userId = jwtUtils.extractUserId(token);
            String role = jwtUtils.extractRole(token);
            if (userId != null) {
                UserContext.setUserId(userId);
            }
            if (StringUtils.hasText(role)) {
                UserContext.setRole(role);
            }
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
            throw new com.rental.backend.exception.BusinessException(401, "Token无效或已过期");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {
        UserContext.clear(); // 务必清理 ThreadLocal，防止内存泄漏
    }

    private boolean isPublicEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if ("GET".equalsIgnoreCase(method)) {
            if ("/api/accounts".equals(path)) {
                return true;
            }
            if (path.matches("/api/accounts/\\d+")) {
                return true;
            }
        }

        return "POST".equalsIgnoreCase(method) && "/api/accounts/search".equals(path);
    }
}
