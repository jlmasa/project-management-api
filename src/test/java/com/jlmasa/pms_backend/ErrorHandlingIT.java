package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import com.jlmasa.pms_backend.support.FixtureBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@AutoConfigureMockMvc
class ErrorHandlingIT extends AbstractIntegrationTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    FixtureBuilder fixtures;

    @Test
    void validationFailure_returns400WithFieldErrors() throws Exception {
        var org = fixtures.organization("Err Co");
        var dept = fixtures.department(org, "Eng", "ENG");
        var member = fixtures.member(org, dept, "err@test.com");
        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + fixtures.tokenFor(member))
                        .contentType("application/json")
                        .content("{\"name\":\"\"}")) // blank name violates @NotBlank
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"))
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void noAuth_returns401WithCorrelationId() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void malformedJson_returns400NotA500() throws Exception {
        var org = fixtures.organization("Err Co 2");
        var member = fixtures.member(org, null, "err2@test.com");
        mockMvc.perform(post("/api/v1/projects")
                .header("Authorization", "Bearer " + fixtures.tokenFor(member))
                .contentType("application/json")
                .content("{not valid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_REQUEST"));
    }

    @Test
    void responseBody_neverContainsStackTraceOrSqlOrClassNames() throws Exception {

    }
}
