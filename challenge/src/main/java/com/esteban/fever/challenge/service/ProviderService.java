package com.esteban.fever.challenge.service;

import com.esteban.fever.challenge.dto.external.PlanListXML;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class ProviderService {

    private final RestTemplate restTemplate;
    private final XmlMapper xmlMapper;
    private final String providerUrl;

    public ProviderService(RestTemplate restTemplate,
                           @Value("${provider.api.url}") String providerUrl) {
        this.restTemplate = restTemplate;
        this.xmlMapper = new XmlMapper();
        this.providerUrl = providerUrl;
    }

    public PlanListXML fetchEvents() {

        log.info("Fetching events with url: {}", providerUrl);

        try {
            String response = restTemplate.getForObject(providerUrl, String.class);

            //Check it has content
            if (response == null || response.isBlank()) {
                log.info("No events found");
                return null;
            }

            log.debug("Events found: {}", response);

            return xmlMapper.readValue(response, PlanListXML.class);

        }catch (RestClientException e) {
            log.error("HTTP error fetching from provider: {}", e.getMessage());
            return null;
        }catch (Exception e) {
            log.error("Error fetching from provider: {}", e.getMessage());
            return null;
        }
    }
}
