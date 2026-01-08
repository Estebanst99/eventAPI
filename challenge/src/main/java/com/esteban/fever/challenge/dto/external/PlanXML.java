package com.esteban.fever.challenge.dto.external;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;

import java.util.List;

@Data
public class PlanXML {
    /**
     *Elemento <base_plan> del XML
     *   <plan plan_id="291"
     *         plan_start_date="2021-06-30T21:00:00"
     *         plan_end_date="2021-06-30T22:00:00"
     *         sell_from="2020-07-01T00:00:00"
     *         sell_to="2021-06-30T20:00:00"
     *         sold_out="false">
     *     <zone>...</zone>
     *     <zone>...</zone>
     *   </plan>
     */

    @JacksonXmlProperty(isAttribute = true, localName = "plan_id")
    private Integer planId;

    @JacksonXmlProperty(isAttribute = true, localName = "plan_start_date")
    private String planStartDate;

    @JacksonXmlProperty(isAttribute = true, localName = "plan_end_date")
    private String planEndDate;

    @JacksonXmlProperty(isAttribute = true, localName = "sell_from")
    private String sellFrom;

    @JacksonXmlProperty(isAttribute = true, localName = "sell_to")
    private String sellTo;

    @JacksonXmlProperty(isAttribute = true, localName = "sold_out")
    private String soldOut;

    @JacksonXmlProperty(localName = "zone")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<ZoneXML> zones;
}
