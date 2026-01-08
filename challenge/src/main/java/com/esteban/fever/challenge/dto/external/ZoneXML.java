package com.esteban.fever.challenge.dto.external;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ZoneXML {

    /**
     *Elemento <base_plan> del XML
     * <zone zone_id="40"
     *         capacity="243"
     *         price="20.00"
     *         name="Platea"
     *         numbered="true" />
     */

    @JacksonXmlProperty(isAttribute = true, localName = "zone_id")
    private Integer zoneId;

    @JacksonXmlProperty(isAttribute = true, localName = "capacity")
    private Integer capacity;

    @JacksonXmlProperty(isAttribute = true, localName = "price")
    private BigDecimal price;

    @JacksonXmlProperty(isAttribute = true, localName = "name")
    private String name;

    @JacksonXmlProperty(isAttribute = true, localName = "numbered")
    private String numbered;
}
