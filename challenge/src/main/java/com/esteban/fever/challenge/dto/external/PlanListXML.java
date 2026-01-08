package com.esteban.fever.challenge.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

import java.util.List;

@Data
@JacksonXmlRootElement(localName = "planList")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlanListXML {

    /**
     * Elemento raiz <planList> del XML
     *     <planList>
     *      <output>
     *        <base_plan>...</base_plan>
     *        <base_plan>...</base_plan>
     *      </output>
     *    </planList>
     */

    @JacksonXmlProperty(isAttribute = true)
    private String version;

    @JacksonXmlProperty(localName = "output")
    private Output output;

    @Data
    public static class Output {
        @JacksonXmlProperty(localName = "base_plan")
        @JacksonXmlElementWrapper(useWrapping = false)
        private List<BasePlanXML> basePlans;
    }
}
