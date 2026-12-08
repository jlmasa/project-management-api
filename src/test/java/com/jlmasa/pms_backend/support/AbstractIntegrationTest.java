package com.jlmasa.pms_backend.support;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import org.testcontainers.utility.DockerImageName;


@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@Import(TestClockConfig.class)
@ExtendWith(SpringExtension.class)
public class AbstractIntegrationTest {

    @org.testcontainers.junit.jupiter.Container
    static final PostgreSQLContainer<?> POSTGRES = new
            PostgreSQLContainer<>(DockerImageName.parse("postgres:16"))
            .withReuse(true);

    @org.springframework.boot.testcontainers.service.connection.ServiceConnection
    static PostgreSQLContainer<?> postgresServiceConnection() {
        return POSTGRES;
    }
}
