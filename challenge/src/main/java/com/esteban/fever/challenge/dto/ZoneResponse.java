package com.esteban.fever.challenge.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ZoneResponse {

    /**
     * Zona de un evento.
     *
     * JSON resultante:
     * {
     *   "zone_id": 40,
     *   "capacity": 243,
     *   "price": 20.00,
     *   "name": "Platea",
     *   "numbered": true
     * }
     */

    @JsonProperty("zone_id")
    private Integer zoneId;

    @JsonProperty("capacity")
    private Integer capacity;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("name")
    private String name;

    @JsonProperty("numbered")
    private Boolean numbered;
}
