package com.example.covoiturage.Config;

import com.example.covoiturage.Auth.Security.CUserDetailsService;
import com.example.covoiturage.Auth.Security.JWTTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

// config/WebSocketAuthInterceptor.java
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    private final JWTTokenProvider jwtTokenProvider;
    private final CUserDetailsService userDetailsService;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {

        if (request instanceof ServletServerHttpRequest servletRequest) {
            String token = servletRequest.getServletRequest().getParameter("token");

            if (token != null && jwtTokenProvider.validateToken(token)) {
                // ✅ Your JWT stores userId as subject, not username
                Long userId = jwtTokenProvider.getUserIdFromJWT(token);
                UserDetails userDetails = userDetailsService.loadUserById(userId);

                // Store username in STOMP session for use in @MessageMapping
                attributes.put("username", userDetails.getUsername());
            }
        }
        return true; // returning false would reject the handshake
    }

    @Override
    public void afterHandshake(ServerHttpRequest req, ServerHttpResponse res,
                               WebSocketHandler handler, Exception ex) {}
}