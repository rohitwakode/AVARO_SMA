package com.Lucifer.SocialMediaApp.security;



import com.Lucifer.SocialMediaApp.service.MessageService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class AuthChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserDetailService userDetailService;
    private final MessageService messageService;

    private static final Pattern CHAT_DESTINATION =
            Pattern.compile("^/topic/chat/(\\d+)$");

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel
    ) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        // 1. Authenticate WebSocket connection
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String token = accessor.getFirstNativeHeader(
                    "Authorization"
            );

            if (token == null || !token.startsWith("Bearer ")) {
                throw new AccessDeniedException(
                        "Missing authentication token"
                );
            }

            token = token.substring(7);

            String username = jwtService.extractUsername(token);

            if (username == null) {
                throw new AccessDeniedException(
                        "Invalid JWT token"
                );
            }

            UserDetails userDetails =
                    userDetailService.loadUserByUsername(username);

            if (!jwtService.isTokenValid(token, userDetails)) {
                throw new AccessDeniedException(
                        "Invalid or expired JWT token"
                );
            }

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            accessor.setUser(authentication);
        }

        // 2. Authorize chat subscriptions
        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {

            if (!(accessor.getUser() instanceof Authentication auth)
                    || !auth.isAuthenticated()) {
                throw new AccessDeniedException("Unauthorized");
            }

            String destination = accessor.getDestination();

            Matcher matcher = destination == null
                    ? null
                    : CHAT_DESTINATION.matcher(destination);

            if (matcher == null || !matcher.matches()) {
                throw new AccessDeniedException(
                        "Subscription not allowed"
                );
            }

            Integer chatId = Integer.valueOf(matcher.group(1));

            boolean isMember = messageService.isChatMember(
                    auth.getName(),
                    chatId
            );

            if (!isMember) {
                throw new AccessDeniedException(
                        "You are not a member of this chat"
                );
            }
        }

        // 3. Allow only the application message endpoint
        if (StompCommand.SEND.equals(accessor.getCommand())) {

            String destination = accessor.getDestination();

            if (!"/app/chat.send".equals(destination)) {
                throw new AccessDeniedException(
                        "Message destination not allowed"
                );
            }

            if (!(accessor.getUser() instanceof Authentication auth)
                    || !auth.isAuthenticated()) {
                throw new AccessDeniedException("Unauthorized");
            }
        }

        return message;
    }
}
