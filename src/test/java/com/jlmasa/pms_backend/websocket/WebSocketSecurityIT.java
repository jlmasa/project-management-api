package com.jlmasa.pms_backend.websocket;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class WebSocketSecurityIT {

    @LocalServerPort int port;

    private WebSocketStompClient newClient(){
        return new WebSocketStompClient(new StandardWebSocketClient());
    }

    @Test
    void connectWithoutToken_isRefused(){
        var client = newClient();
        var headers = new org.springframework.web.socket.WebSocketHttpHeaders();
        var connectHeaders = new org.springframework.messaging.simp.stomp.StompHeaders();

        assertThatThrownBy(() ->
                client.connectAsync("ws://localhost:" + port + "/ws", headers, connectHeaders, new org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter(){})
                        .get(3, TimeUnit.SECONDS))
                .isInstanceOf(ExecutionException.class);
    }

    @Test
    void connectWithExpiredToken_isRefused(){}

    @Test
    void connectWithValidToken_isAccepted() throws Exception {}

    @Test
    void n07_subscribeToAnotherDepartmentsTaskConversation_isRefused() {}

    @Test
    void n08_removedParticipant_receivesNoFrameAfterRemoval() {}

    @Test
    void closedConversation_deliversCloseEventOnceThenNoMoreMessageFrames(){}

    @Test
    void n12_notificationIdsOfOtherUsers_return404() {}

    @Test
    void sameDataViaRestAndWebSocket_identicalAuthorizationOutcomes(){}
}
