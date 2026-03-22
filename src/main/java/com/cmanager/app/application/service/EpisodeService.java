package com.cmanager.app.application.service;

import com.cmanager.app.application.data.EpisodeSeasonAverageDTO;
import com.cmanager.app.application.domain.Episode;
import com.cmanager.app.application.domain.Show;
import com.cmanager.app.application.repository.EpisodeRepository;
import com.cmanager.app.integration.dto.EpisodeRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.math.RoundingMode;

@Service
public class EpisodeService {

    private final EpisodeRepository episodeRepository;

    public EpisodeService(EpisodeRepository episodeRepository) {
        this.episodeRepository = episodeRepository;
    }

    @Transactional
    public void insertNewEpisodes(Show show, List<EpisodeRequestDTO> episodes) {
        if (episodes == null || episodes.isEmpty()) {
            return;
        }

        for (EpisodeRequestDTO dto : episodes) {
            if (dto == null || dto.id() == null) {
                continue;
            }

            if (episodeRepository.existsByIdIntegration(dto.id())) {
                continue;
            }

            final var entity = new Episode();
            entity.setIdIntegration(dto.id());
            entity.setFkShow(show.getIdIntegration());
            entity.setName(dto.name());
            entity.setSeason(dto.season());
            entity.setNumber(dto.number());
            entity.setType(dto.type());
            entity.setRuntime(dto.runtime());
            entity.setSummary(dto.summary());

            if (dto.airdate() != null) entity.setAirdate(LocalDate.parse(dto.airdate()));
            if (dto.airtime() != null) entity.setAirtime(LocalTime.parse(dto.airtime()));
            if (dto.airstamp() != null) entity.setAirstamp(dto.airstamp());
            if (dto.rating() != null) entity.setRating(dto.rating().average());

            episodeRepository.save(entity);
        }
    }

    @Transactional(readOnly = true)
    public List<EpisodeSeasonAverageDTO> averageRatingBySeason() {
        final List<Episode> episodes = episodeRepository.findAll();
        if (episodes == null || episodes.isEmpty()) {
            throw new EntityNotFoundException("Episodes not found");
        }

        final Map<Integer, List<Episode>> episodesBySeason = episodes.stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getSeason() != null)
                .collect(Collectors.groupingBy(Episode::getSeason));

        if (episodesBySeason.isEmpty()) {
            throw new EntityNotFoundException("Episodes not found");
        }

        return episodesBySeason.keySet().stream()
                .sorted()
                .map(season -> {
                    final List<Episode> group = episodesBySeason.get(season);
                    BigDecimal sum = BigDecimal.ZERO;
                    int ratingCount = 0;

                    for (Episode e : group) {
                        if (e.getRating() != null) {
                            sum = sum.add(e.getRating());
                            ratingCount++;
                        }
                    }

                    final BigDecimal average = ratingCount == 0
                            ? BigDecimal.ZERO.setScale(2)
                            : sum.divide(BigDecimal.valueOf(ratingCount), 2, RoundingMode.HALF_UP);

                    return new EpisodeSeasonAverageDTO(season, average);
                })
                .toList();
    }
}

