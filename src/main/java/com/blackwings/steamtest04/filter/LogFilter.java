package com.blackwings.steamtest04.filter;

import com.blackwings.steamtest04.service.SystemLogService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@WebFilter(urlPatterns = {"/*"})
public class LogFilter implements Filter {

    @Autowired
    private SystemLogService systemLogService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 获取请求URI
        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        String ip = getClientIpAddress(httpRequest);
        
        // 执行请求链
        chain.doFilter(request, response);
        
        // 在请求处理后记录日志
        logAfterRequest(httpRequest, uri, method, ip);
    }
    
    private void logAfterRequest(HttpServletRequest request, String uri, String method, String ip) {
        // 获取当前登录用户信息
        HttpSession session = request.getSession(false);
        Integer userId = null;
        String username = null;
        
        if (session != null) {
            Object userObj = session.getAttribute("user");
            if (userObj != null) {
                try {
                    if (userObj instanceof com.blackwings.steamtest04.dto.LoginResponseDTO.UserInfo) {
                        com.blackwings.steamtest04.dto.LoginResponseDTO.UserInfo userInfo = 
                            (com.blackwings.steamtest04.dto.LoginResponseDTO.UserInfo) userObj;
                        userId = userInfo.getId();
                        username = userInfo.getUsername();
                    }
                } catch (Exception e) {

                }
            }
        }
        
        // 根据请求URI和方法判断用户行为并记录日志
        if (userId != null && username != null) {
            // 记录通用的访问日志
            if (uri.startsWith("/api/")) {
                // 记录API访问
                String action = "API_ACCESS";
                String description = "用户 " + username + " 访问了API: " + uri + " (" + method + ")";
                systemLogService.logAction(userId, username, action, description, ip);
            }
        }
    }
    
    /**
     * 获取客户端真实IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是本地地址，获取实际IP
        if ("0:0:0:0:0:0:0:1".equals(ip) || "127.0.0.1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }
}