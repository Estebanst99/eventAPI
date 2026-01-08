package com.esteban.fever.challenge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventDetail {

    /**
     * Detalles del evento (fechas, zonas).
     *
     * {
     *   "event_id": 291,
     *   "event_start_date": "2021-06-30T21:00:00",
     *   "event_end_date": "2021-06-30T22:00:00",
     *   "sell_from": "2020-07-01T00:00:00",
     *   "sell_to": "2021-06-30T20:00:00",
     *   "sold_out": false,
     *   "zones": [...]
     * }
     */

    @JsonProperty("event_id")
    private Integer eventId;

    @JsonProperty("event_start_date")
    private String eventStartDate;

    @JsonProperty("event_end_date")
    private String eventEndDate;

    @JsonProperty("sell_from")
    private String sellFrom;

    @JsonProperty("sell_to")
    private String sellTo;

    @JsonProperty("sold_out")
    private Boolean soldOut;

    @JsonProperty("zones")
    private List<ZoneResponse> zones;


}
