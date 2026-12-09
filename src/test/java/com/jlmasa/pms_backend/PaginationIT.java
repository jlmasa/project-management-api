package com.jlmasa.pms_backend;

import com.jlmasa.pms_backend.support.AbstractIntegrationTest;
import com.jlmasa.pms_backend.support.FixtureBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import java.util.HashSet;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@AutoConfigureMockMvc
class PaginationIT extends AbstractIntegrationTest  {

    @Autowired MockMvc mockMvc;
    @Autowired FixtureBuilder fixtures;

    @Test
    void pageSizeAboveMaxIsCapped () throws Exception{
        var org = fixtures.organization("Page Co");
        var member = fixtures.member(org, null, "page@test.com");
        mockMvc.perform(get("/api/v1/notifications?size=500")
                .header("Authorization", "Bearer "+fixtures.tokenFor(member)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));
    }

    @Test
    void keysetPagingThrough250Messages_noDuplicatesNoGaps() throws Exception {
        Set<String> seenIds = new HashSet<>();

        assertThat(seenIds).hasSize(250);
    }

    @Test
    void unknownSortFieldIsRejected() throws Exception {
        var org = fixtures.organization("Sort Co");
        var member = fixtures.member(org, null, "sort@test.com");
        mockMvc.perform(get("/api/v1/projects?sortField=passwordHas")
                .header("Authorization", "Bearer " + fixtures.tokenFor(member)))
                .andExpect(status().isBadRequest());
    }

}
