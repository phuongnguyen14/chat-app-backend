package com.heroku.chat.websocket;

import com.heroku.chat.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Interceptor cho STOMP channel.
 * Khi client gửi CONNECT frame với header "Authorization: Bearer <token>",
 * interceptor validate JWT và set user principal vào STOMP session.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) return message;

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = resolveToken(accessor);

            if (StringUtils.hasText(token) && jwtUtil.isValid(token)) {
                String email = jwtUtil.extractEmail(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                var auth = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                accessor.setUser(auth);
                log.debug("WebSocket authenticated: {}", email);
            } else {
                log.warn("WebSocket CONNECT missing or invalid JWT");
                // Không reject cứng – cho phép connect anonymous
                // Nếu muốn bắt buộc auth, throw new AccessDeniedException("Invalid token")
            }
        }

        return message;
    }

    /**
     * Đọc token từ STOMP native header "Authorization" hoặc "token".
     * Client có thể gửi:
     *   - headers: { Authorization: "Bearer <token>" }
     *   - headers: { token: "<token>" }
     */
    private String resolveToken(StompHeaderAccessor accessor) {
        // Cách 1: Authorization: Bearer <token>
        String bearer = accessor.getFirstNativeHeader("Authorization");
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        // Cách 2: token: <token> (SockJS fallback)
        String token = accessor.getFirstNativeHeader("token");
        if (StringUtils.hasText(token)) {
            return token;
        }
        return null;
    }
}
