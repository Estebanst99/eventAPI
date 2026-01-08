package com.esteban.fever.challenge.dto.external;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Data;

import java.util.List;

@Data
public class BasePlanXML {

    /**
     * Elemento <base_plan> del XML
     *    <base_plan base_plan_id="322" sell_mode="online" organizer_company_id="2" title="Pantomima Full">
     *     <plan>...</plan>
     *     <plan>...</plan>
     *   </base_plan>
     */

    @JacksonXmlProperty(isAttribute = true, localName = "base_plan_id")
    private Integer basePlanId;

    @JacksonXmlProperty(isAttribute = true, localName = "sell_mode")
    private String sellMode;

    @JacksonXmlProperty(isAttribute = true, localName = "title")
    private String title;

    //EST: It´s not always present
    @JacksonXmlProperty(isAttribute = true, localName = "organizer_company_id")
    private Integer organizerCompanyId;

    @JacksonXmlProperty(localName = "plan")
    @JacksonXmlElementWrapper(useWrapping = false)
    private List<PlanXML> plans;
}
