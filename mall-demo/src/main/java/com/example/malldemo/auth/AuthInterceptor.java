package com.example.malldemo.auth;

import com.example.malldemo.exception.BusinessException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    /** 拦截器和 Controller 共用的请求属性名。 */
    public static final String ATTR_USER_ID = "currentUserId";

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || authorization.isBlank()) {
            throw new BusinessException(401, "未登录，请先登录");
        }

        // 一次解析拿到全部信息：用户 ID 和角色，避免重复验签。
        Claims claims = jwtUtil.parse(authorization);
        if (claims == null) {
            throw new BusinessException(401, "登录已失效，请重新登录");
        }

        Long userId = Long.valueOf(claims.getSubject());
        String role = claims.get("role", String.class);
        request.setAttribute(ATTR_USER_ID, userId);

        // 静态资源等请求的 handler 不是方法，不做角色判断。
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 方法上的注解优先，方法没有再看类上。
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }

        // 角色不符：接口存在但没有权限，按约定返回 403。
        if (!requireRole.value().equals(role)) {
            throw new BusinessException(403, "无权限访问，需要 " + requireRole.value() + " 角色");
        }
        return true;
    }
}
