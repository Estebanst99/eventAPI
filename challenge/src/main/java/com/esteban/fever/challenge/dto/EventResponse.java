package com.esteban.fever.challenge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventResponse {

    /**
     * Evento individual.
     * {
     *   "base_event_id": 291,
     *   "sell_mode": "online",
     *   "title": "Camela en concierto",
     *   "organizer_company_id": 1,
     *   "event": {...}
     * }
     */

    @JsonProperty("base_event_id")
    private Integer baseEventId;

    @JsonProperty("sell_mode")
    private String sellMode;

    @JsonProperty("title")
    private String title;

    @JsonProperty("organizer_company_id")
    private Integer organizerCompanyId;

    @JsonProperty("event")
    private EventDetail event;
}
