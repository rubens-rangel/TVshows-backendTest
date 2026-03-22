package com.cmanager.app.application.service;

import com.cmanager.app.application.data.ShowDTO;
import com.cmanager.app.application.domain.Show;
import com.cmanager.app.application.repository.ShowRepository;
import com.cmanager.app.integration.client.RequestService;
import com.cmanager.app.integration.dto.ShowsRequestDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShowService {

    private final RequestService requestService;
    private final ShowRepository showRepository;
    private final EpisodeService episodeService;

    public ShowService(RequestService requestService, ShowRepository showRepository, EpisodeService episodeService) {
        this.requestService = requestService;
        this.showRepository = showRepository;
        this.episodeService = episodeService;
    }

    @Transactional
    public ShowDTO syncShow(String showName) {
        final ShowsRequestDTO tvShow = requestService.getShow(showName);
        if (tvShow == null || tvShow.id() == null) {
            throw new EntityNotFoundException("Show not found");
        }
        if (tvShow._embedded() == null || tvShow._embedded().episodes() == null) {
            throw new EntityNotFoundException("Show episodes not found");
        }

        final Integer idIntegration = tvShow.id();

        Show show = showRepository.findByIdIntegration(idIntegration).orElse(null);
        if (show == null) {
            show = mapToEntity(tvShow);
            show = showRepository.save(show);
        }

        episodeService.insertNewEpisodes(show, tvShow._embedded().episodes());
        return ShowDTO.convertEntity(show);
    }

    @Transactional(readOnly = true)
    public Page<Show> findByNameContainingIgnoreCase(String name, Pageable pageable) {
        return showRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    private Show mapToEntity(ShowsRequestDTO dto) {
        final var show = new Show();
        show.setIdIntegration(dto.id());
        show.setName(dto.name());
        show.setType(dto.type());
        show.setLanguage(dto.language());
        show.setStatus(dto.status());
        show.setRuntime(dto.runtime());
        show.setAverageRuntime(dto.averageRuntime());
        show.setOfficialSite(dto.officialSite());
        show.setRating(dto.rating() != null ? dto.rating().average() : null);
        show.setSummary(dto.summary());
        return show;
    }
}

