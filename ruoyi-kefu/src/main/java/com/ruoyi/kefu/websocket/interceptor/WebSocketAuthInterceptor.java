package com.ruoyi.kefu.websocket.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * WebSocket握手拦截器 - 认证并传递用户信息
 */
@Component
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketAuthInterceptor.class);

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        if (request instanceof ServletServerHttpRequest) {
            HttpServletRequest servletRequest = ((ServletServerHttpRequest) request).getServletRequest();

            // 从请求参数中获取用户信息
            String userId = servletRequest.getParameter("userId");
            String userName = servletRequest.getParameter("userName");
            String userType = servletRequest.getParameter("userType"); // customer-客服, visitor-访客

            if (userId != null && userName != null && userType != null) {
                attributes.put("userId", Long.parseLong(userId));
                attributes.put("userName", userName);
                attributes.put("userType", userType);
                log.info("WebSocket握手成功: userId={}, userName={}, userType={}", userId, userName, userType);
                return true;
            }
            log.warn("WebSocket握手失败: 缺少必要参数");
        }
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 握手完成后的处理
    }
}
