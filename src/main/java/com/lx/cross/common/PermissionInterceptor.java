package com.lx.cross.common;

import cn.hutool.core.util.StrUtil;
import com.lx.cross.module.system.entity.SysOperLog;
import com.lx.cross.module.system.mapper.SysOperLogMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;

@Component
public class PermissionInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final SysOperLogMapper operLogMapper;

    public PermissionInterceptor(JwtUtil jwtUtil, SysOperLogMapper operLogMapper) {
        this.jwtUtil = jwtUtil;
        this.operLogMapper = operLogMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        request.setAttribute("_operStart", System.currentTimeMillis());

        if (!(handler instanceof HandlerMethod)) return true;
        HandlerMethod hm = (HandlerMethod) handler;

        RequirePermission annotation = hm.getMethodAnnotation(RequirePermission.class);
        if (annotation == null) {
            annotation = hm.getBeanType().getAnnotation(RequirePermission.class);
        }
        if (annotation == null) {
            // 无注解 = 无需登录，直接放行
            return true;
        }

        // 需要登录
        String token = extractToken(request);
        if (StrUtil.isBlank(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录，请先登录\",\"data\":null}");
            return false;
        }

        if (jwtUtil.isExpired(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"登录已过期，请重新登录\",\"data\":null}");
            return false;
        }

        // 获取用户权限并存入上下文
        String userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(Long.valueOf(userId));
        loginUser.setUsername(username);
        UserContext.set(loginUser);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Long startTime = (Long) request.getAttribute("_operStart");
        if (startTime != null && UserContext.getUserId() != null) {
            try {
                SysOperLog log = new SysOperLog();
                log.setUserId(UserContext.getUserId());
                log.setUsername(UserContext.get().getUsername());
                log.setModule(extractModule(request.getRequestURI()));
                log.setAction(request.getMethod());
                log.setRequestMethod(request.getMethod());
                log.setRequestUrl(request.getRequestURI());
                String qs = request.getQueryString();
                log.setRequestParam(qs != null && qs.length() > 500 ? qs.substring(0, 500) : qs);
                log.setResult(ex == null ? "success" : (ex.getMessage() != null ? ex.getMessage().substring(0, Math.min(ex.getMessage().length(), 200)) : "error"));
                log.setCostTime(System.currentTimeMillis() - startTime);
                log.setIp(getClientIp(request));
                operLogMapper.insert(log);
            } catch (Exception e) {
                // 操作日志记录失败不影响主流程，输出错误便于排查
                System.err.println("[operLog] write failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
        UserContext.remove();
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return request.getParameter("token");
    }

    private String extractModule(String uri) {
        // /api/sys/user/page -> sys:user
        if (uri == null) return "";
        String[] parts = uri.split("/");
        if (parts.length >= 4) {
            return parts[2] + ":" + parts[3];
        }
        return uri;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip != null && ip.length() > 50 ? ip.substring(0, 50) : ip;
    }
}
