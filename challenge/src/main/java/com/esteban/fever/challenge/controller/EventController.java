package com.esteban.fever.challenge.controller;

import com.esteban.fever.challenge.dto.EventListResponse;
import com.esteban.fever.challenge.service.EventService;
import com.esteban.fever.challenge.service.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Events API", description = "Endpoint para buscar eventos")
public class EventController {

    private final EventService eventService;


    /**
     * Health check endpoint.
     * @return 200 OK con info de estado
     */
    @GetMapping("/health")
    @Operation(
            summary = "Health check",
            description = "Verifica que la API está funcionando correctamente y retorna estadísticas básicas"
    )
    @ApiResponse(
            responseCode = "200",
            description = "API funcionando correctamente",
            content = @Content(mediaType = "application/json")
    )
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();

        try {
           //Basic info
            health.put("status", "UP");
            health.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(health);

        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("error", e.getMessage());
            log.error("Health check failed", e);
            return ResponseEntity.ok(health);
        }
    }

    /**
     * Busca eventos cuya fecha de inicio esté dentro del rango especificado.
     *
     * @param startsAt Timestamp
     * @param endsAt Timestamp
     * @return Response con lista de eventos o error 400
     */
    @GetMapping
    @Operation(
            summary = "Buscar eventos por rango de fechas",
            description = "Devuelve todos los eventos cuya fecha de inicio esté dentro del rango especificado usando formato ISO-8601 UTC"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda exitosa (puede devolver lista vacía si no hay eventos)",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EventListResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetros inválidos ",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json")
            )
    })
    public ResponseEntity<EventListResponse> searchEvents(

            @Parameter(
                    description = "Fecha inical en formato ISO-8601 UTC",
                    example = "2017-07-21T17:32:28Z",
                    required = true
            )
            @RequestParam(name = "starts_at")
            Instant startsAt,

            @Parameter(
                    description = "Fecha final en formato ISO-8601 UTC",
                    example = "2017-07-22T17:32:28Z",
                    required = true
            )
            @RequestParam(name = "ends_at")
            Instant endsAt
    ) {

        log.info("GET /search - starts_at={}, ends_at={}", startsAt, endsAt);

        if (!startsAt.isBefore(endsAt)) {
            log.warn("Invalid date range: starts_at ({}) must be < ends_at ({})",
                    startsAt, endsAt);

            return ResponseEntity
                    .badRequest()
                    .body(EventListResponse.builder()
                            .events(java.util.Collections.emptyList())
                            .build());
        }

        EventListResponse response = eventService.searchEvents(startsAt, endsAt);

        log.info("Returning {} events for range [{}, {})",
                response.getEvents().size(), startsAt, endsAt);

        return ResponseEntity.ok(response);
    }
}
