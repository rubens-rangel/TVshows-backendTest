package com.cmanager.app.application.service;

import com.cmanager.app.application.domain.Episode;
import com.cmanager.app.application.domain.Show;
import com.cmanager.app.application.repository.EpisodeRepository;
import com.cmanager.app.integration.dto.EpisodeRequestDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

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
                // evita duplicidade conforme exigido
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
}

