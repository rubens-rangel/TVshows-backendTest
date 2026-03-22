package com.cmanager.app.application.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(
        name = "EpisodeSeasonAverageDTO",
        description = "Média do rating dos episódios agrupados por season"
)
@JsonIgnoreProperties(ignoreUnknown = true)
public record EpisodeSeasonAverageDTO(
        @JsonProperty("season")
        @Schema(name = "season", description = "Número da temporada")
        Integer season,

        @JsonProperty("averageRating")
        @Schema(name = "averageRating", description = "Média do rating (ignora valores nulos)")
        BigDecimal averageRating
) {
}

