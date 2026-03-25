package com.cmanager.app.application.controller;

import com.cmanager.app.application.data.ShowCreateRequest;
import com.cmanager.app.application.data.EpisodeSeasonAverageDTO;
import com.cmanager.app.application.data.ShowDTO;
import com.cmanager.app.application.service.EpisodeService;
import com.cmanager.app.application.service.ShowService;
import com.cmanager.app.core.data.PageResultResponse;
import com.cmanager.app.core.utils.Util;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.PageImpl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(
        name = "ShowController",
        description = "API de sincronizacao de TV shows"
)
public class ShowController {

    private final ShowService showService;
    private final EpisodeService episodeService;

    public ShowController(ShowService showService, EpisodeService episodeService) {
        this.showService = showService;
        this.episodeService = episodeService;
    }

    @Operation(
            summary = "Sincroniza um show",
            description = "Consome a API do TVMaze e persiste Show + Episodes. Somente ADMIN pode executar.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Show sincronizado"),
                    @ApiResponse(responseCode = "403", description = "Usuário sem perfil ADMIN")
            }
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/show")
    public ResponseEntity<ShowDTO> sync(@RequestBody @Valid ShowCreateRequest req) {
        return ResponseEntity.ok(showService.syncShow(req.name()));
    }

    @Operation(
            summary = "Listagem de shows",
            description = "Retorna shows com filtro por nome (contém ignore case) e paginação/ordenação.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Consulta realizada com sucesso")
            }
    )
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/shows")
    public ResponseEntity<PageResultResponse<ShowDTO>> list(
            @Parameter(description = "Filtro por nome (contém ignore case)", example = "star")
            @RequestParam(name = "name", required = false, defaultValue = "") String name,
            @Parameter(description = "Número da página (inicia em 0)", example = "0")
            @RequestParam(value = "page", defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(value = "size", defaultValue = "10") int size,
            @Parameter(description = "Campo para ordenação", example = "name")
            @RequestParam(value = "sortField", defaultValue = "name") String sortField,
            @Parameter(description = "Direção da ordenação (ASC ou DESC)", example = "ASC")
            @RequestParam(value = "sortOrder", defaultValue = "ASC") String sortOrder
    ) {
        final var pageable = Util.getPageable(page, size, sortField, sortOrder);
        final var showsPage = showService.findByNameContainingIgnoreCase(name, pageable);

        final var showDTOs = showsPage.stream()
                .map(ShowDTO::convertEntity)
                .toList();

        final var pageShowsDTO = new PageImpl<>(
                showDTOs,
                pageable,
                showsPage.getTotalElements()
        );

        return ResponseEntity.ok(PageResultResponse.from(pageShowsDTO));
    }

    @Operation(
            summary = "Média por temporada",
            description = "Agrupa episódios por season e calcula a média de rating ignorando nulos. Se todos os ratings forem nulos em uma season, retorna 0.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Médias calculadas com sucesso"),
                    @ApiResponse(responseCode = "404", description = "Quando não houver episódios")
            }
    )
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/episodes/average")
    public ResponseEntity<List<EpisodeSeasonAverageDTO>> averageRatingBySeason() {
        return ResponseEntity.ok(episodeService.averageRatingBySeason());
    }
}

