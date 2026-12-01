package com.jlmasa.pms_backend.notification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationIT {

    @Autowired
    MockMvc mockMvc;

    @Test
    void n12_markingAnotherUsersNotificationAsRead_returns404() throws Exception {}

    @Test
    void disablingAnEventType_preventsTheNotificationFromBeingCreated() throws Exception{}
}
