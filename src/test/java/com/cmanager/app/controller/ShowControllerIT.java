package com.cmanager.app.controller;

import com.cmanager.app.application.repository.EpisodeRepository;
import com.cmanager.app.application.repository.ShowRepository;
import com.cmanager.app.integration.client.RequestService;
import com.cmanager.app.integration.dto.EpisodeRequestDTO;
import com.cmanager.app.integration.dto.RatingDTO;
import com.cmanager.app.integration.dto.ShowsRequestDTO;
import com.cmanager.app.config.AbstractPostgresContainerIT;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static java.util.UUID.randomUUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ShowControllerIT extends AbstractPostgresContainerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    ShowRepository showRepository;

    @Autowired
    EpisodeRepository episodeRepository;

    @MockBean
    RequestService requestService;

    @Test
    @DisplayName("POST /api/show (USER) retorna 403")
    @WithMockUser(roles = "USER")
    void post_sync_user_forbidden() throws Exception {
        mockMvc.perform(post("/api/show")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new com.cmanager.app.application.data.ShowCreateRequest("any"))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /api/show (ADMIN) cria e ignora duplicados")
    @WithMockUser(roles = "ADMIN")
    void post_sync_admin_inserts_onlyNewEpisodes() throws Exception {
        final String showName = "Show_" + randomUUID();

        when(requestService.getShow(showName))
                .thenReturn(tvShowWithEpisodes(showName, List.of(
                        episode(1001, "Ep1", 1, 1, new BigDecimal("7.0")),
                        episode(1002, "Ep2", 1, 2, new BigDecimal("8.0"))
                )));

        mockMvc.perform(post("/api/show")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new com.cmanager.app.application.data.ShowCreateRequest(showName))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(showName))
                .andExpect(jsonPath("$.id").isNotEmpty());

        assertThat(showRepository.findByIdIntegration(10)).isPresent();
        assertThat(episodeRepository.count()).isEqualTo(2);

        when(requestService.getShow(showName))
                .thenReturn(tvShowWithEpisodes(showName, List.of(
                        episode(1002, "Ep2", 1, 2, new BigDecimal("8.0")), // já existe
                        episode(1003, "Ep3", 1, 3, new BigDecimal("9.0"))  // novo
                )));

        mockMvc.perform(post("/api/show")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new com.cmanager.app.application.data.ShowCreateRequest(showName))))
                .andExpect(status().isOk());

        assertThat(episodeRepository.count()).isEqualTo(3);
    }

    private ShowsRequestDTO tvShowWithEpisodes(String showName, List<EpisodeRequestDTO> episodes) {
        return new ShowsRequestDTO(
                10, // id_integration
                showName,
                "Scripted",
                "English",
                "Running",
                58,
                60,
                "https://example.com",
                new RatingDTO(new BigDecimal("8.1")),
                "summary",
                new ShowsRequestDTO.Embedded(episodes)
        );
    }

    private EpisodeRequestDTO episode(Integer id, String name, Integer season, Integer number, BigDecimal avg) {
        return new EpisodeRequestDTO(
                id,
                name,
                season,
                number,
                "regular",
                "2011-10-10",
                "21:00",
                OffsetDateTime.of(2011, 10, 10, 21, 0, 0, 0, ZoneOffset.UTC),
                58,
                new RatingDTO(avg),
                "summary"
        );
    }
}

