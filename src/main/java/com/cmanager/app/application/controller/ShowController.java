package com.cmanager.app.application.controller;

import com.cmanager.app.application.data.ShowCreateRequest;
import com.cmanager.app.application.data.ShowDTO;
import com.cmanager.app.application.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(
        name = "ShowController",
        description = "API de sincronizacao de TV shows"
)
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @Operation(
            summary = "Sincroniza um show",
            description = "Consome a API do TVMaze e persiste Show + Episodes. Somente ADMIN pode executar."
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/show")
    public ResponseEntity<ShowDTO> sync(@RequestBody @Valid ShowCreateRequest req) {
        return ResponseEntity.ok(showService.syncShow(req.name()));
    }
}

