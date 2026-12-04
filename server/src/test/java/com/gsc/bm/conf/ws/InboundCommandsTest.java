package com.gsc.bm.conf.ws;

import com.gsc.bm.service.session.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * QI-3a (QI-R20): the inbound channel accepts from a client only the commands a client sends (CONNECT, SEND, SUBSCRIBE, UNSUBSCRIBE,
 * DISCONNECT) and the heartbeats. Any other command, from an authenticated session too, stops before the handlers.
 */
class InboundCommandsTest {

    private final DestinationPolicy policy = mock(DestinationPolicy.class);
    private final ActiveSessions sessions = new ActiveSessions();
    private final AuthChannelInterceptorAdapter interceptor = new AuthChannelInterceptorAdapter(mock(AuthService.class), sessions, policy);

    private static Message<byte[]> frame(StompHeaderAccessor headers, String body) {
        headers.setUser(() -> "alice");
        headers.setSessionId("s-alice");
        return MessageBuilder.createMessage(body.getBytes(), headers.getMessageHeaders());
    }

    @Test
    void commandsAClientDoesNotSendNeverReachTheHandlers() {
        sessions.claim("alice", "s-alice");
        EnumSet<StompCommand> foreign = EnumSet.complementOf(EnumSet.of(StompCommand.CONNECT, StompCommand.SEND,
                StompCommand.SUBSCRIBE, StompCommand.UNSUBSCRIBE, StompCommand.DISCONNECT));
        assertTrue(foreign.contains(StompCommand.MESSAGE) && foreign.contains(StompCommand.STOMP));
        for (StompCommand command : foreign) {
            StompHeaderAccessor headers = StompHeaderAccessor.create(command);
            headers.setDestination("/app/game/g1/bob/view");
            Message<byte[]> message = frame(headers, "bob");
            assertThrows(AccessDeniedException.class, () -> interceptor.preSend(message, mock(MessageChannel.class)), command.name());
        }
        verifyNoInteractions(policy);
    }

    @Test
    void theCommandsOfAClientAndTheHeartbeatsStillPass() {
        sessions.claim("alice", "s-alice");
        for (StompCommand command : EnumSet.of(StompCommand.UNSUBSCRIBE, StompCommand.DISCONNECT)) {
            StompHeaderAccessor headers = StompHeaderAccessor.create(command);
            Message<byte[]> message = frame(headers, "");
            assertSame(message, interceptor.preSend(message, mock(MessageChannel.class)), command.name());
        }
        StompHeaderAccessor heartbeat = StompHeaderAccessor.createForHeartbeat();
        Message<byte[]> beat = MessageBuilder.createMessage(new byte[0], heartbeat.getMessageHeaders());
        assertSame(beat, interceptor.preSend(beat, mock(MessageChannel.class)));
        StompHeaderAccessor send = StompHeaderAccessor.create(StompCommand.SEND);
        send.setDestination("/app/session/resume");
        Message<byte[]> sent = frame(send, "");
        assertSame(sent, interceptor.preSend(sent, mock(MessageChannel.class)));
        verify(policy).check("alice", "/app/session/resume", false, sent.getPayload());
    }
}
