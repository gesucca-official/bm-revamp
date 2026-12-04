package com.gsc.bm.conf.ws;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.messaging.MessageSecurityMetadataSourceRegistry;
import org.springframework.security.config.annotation.web.socket.AbstractSecurityWebSocketMessageBrokerConfigurer;

@Configuration
public class WebSocketAuthorizationSecurityConfig extends AbstractSecurityWebSocketMessageBrokerConfigurer {

    /**
     * Second line: which frame commands reach this point is decided before, by {@link AuthChannelInterceptorAdapter} (QI-3a,
     * QI-R20); here {@code /app/**} admits only the message type of a SEND, never a SUBSCRIBE or another type.
     */
    @Override
    protected void configureInbound(final MessageSecurityMetadataSourceRegistry messages) {
        messages.simpTypeMatchers(org.springframework.messaging.simp.SimpMessageType.DISCONNECT).permitAll()
                .nullDestMatcher().authenticated()
                .simpMessageDestMatchers("/app/**").authenticated()
                .simpSubscribeDestMatchers("/user/queue/**", "/topic/**").authenticated()
                .anyMessage().denyAll();
    }

    @Override
    protected boolean sameOriginDisabled() {
        return true;
    }

}
