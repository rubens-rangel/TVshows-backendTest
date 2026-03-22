package com.cmanager.app.controller;

import com.cmanager.app.application.domain.Episode;
import com.cmanager.app.application.domain.Show;
import com.cmanager.app.application.repository.EpisodeRepository;
import com.cmanager.app.application.repository.ShowRepository;
import com.cmanager.app.config.AbstractPostgresContainerIT;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ShowQueryControllerIT extends AbstractPostgresContainerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ShowRepository showRepository;

    @Autowired
    EpisodeRepository episodeRepository;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void clean() {
        // FK episode -> show(id_integration)
        episodeRepository.deleteAll();
        showRepository.deleteAll();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/shows (USER) - paginação e filtro por nome")
    void get_shows_user_ok_withPaginationAndFilter() throws Exception {
        seedShow(10, "Alpha");
        seedShow(11, "Gamma");

        mockMvc.perform(get("/api/shows")
                        .param("name", "a")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortField", "name")
                        .param("sortOrder", "ASC")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.items[0].name").value("Alpha"))
                .andExpect(jsonPath("$.items[0].id").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/episodes/average (USER) - 404 quando não houver episódios")
    void get_average_user_notFoundWhenNoEpisodes() throws Exception {
        mockMvc.perform(get("/api/episodes/average")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/episodes/average"))
                .andExpect(jsonPath("$.message", containsString("Episodes not found")));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("GET /api/episodes/average (USER) - calcula média por season ignorando nulls")
    void get_average_user_ok_averageBySeasonIgnoringNulls() throws Exception {
        seedShow(10, "S");

        seedEpisode(1001, 10, 1, new BigDecimal("7.0"));
        seedEpisode(1002, 10, 1, null);
        seedEpisode(1003, 10, 2, null);

        mockMvc.perform(get("/api/episodes/average")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].season").value(1))
                .andExpect(jsonPath("$[0].averageRating").value(7.0))
                .andExpect(jsonPath("$[1].season").value(2))
                .andExpect(jsonPath("$[1].averageRating").value(0.0));
    }

    private void seedShow(int idIntegration, String name) {
        final var show = new Show();
        show.setIdIntegration(idIntegration);
        show.setName(name);
        showRepository.save(show);
    }

    private void seedEpisode(int idIntegration, int fkShow, Integer season, BigDecimal rating) {
        final var ep = new Episode();
        ep.setIdIntegration(idIntegration);
        ep.setFkShow(fkShow);
        ep.setSeason(season);
        ep.setRating(rating);
        episodeRepository.save(ep);
    }
}

