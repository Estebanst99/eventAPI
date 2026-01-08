package com.esteban.fever.challenge.service;

import com.esteban.fever.challenge.dto.external.PlanListXML;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProviderServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private ProviderService providerService;

    private static final String PROVIDER_URL = "https://test-provider.com/events";

    @BeforeEach
    void setUp() {
        providerService = new ProviderService(restTemplate, PROVIDER_URL);
    }

    @Test
    void fetchEvents_ShouldReturnPlanList_OnSuccess() {

        String mockXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <planList>
                <output>
                    <base_plan base_plan_id="291" sell_mode="online" title="Test">
                        <plan plan_id="291" plan_start_date="2021-06-30T21:00:00"
                              plan_end_date="2021-06-30T22:00:00"
                              sell_from="2020-07-01T00:00:00"
                              sell_to="2021-06-30T20:00:00"
                              sold_out="false">
                            <zone zone_id="40" capacity="200" price="20.00" 
                                  name="Platea" numbered="true"/>
                        </plan>
                    </base_plan>
                </output>
            </planList>
            """;

        when(restTemplate.getForObject(eq(PROVIDER_URL), eq(String.class)))
                .thenReturn(mockXml);
        PlanListXML result = providerService.fetchEvents();

        assertNotNull(result);
        assertNotNull(result.getOutput());
        assertNotNull(result.getOutput().getBasePlans());
        assertEquals(1, result.getOutput().getBasePlans().size());
    }

    @Test
    void fetchEvents_ShouldReturnNull_OnEmptyResponse() {
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenReturn("");
        PlanListXML result = providerService.fetchEvents();

        assertNull(result);
    }

    @Test
    void fetchEvents_ShouldReturnNull_OnHttpError() {
        when(restTemplate.getForObject(anyString(), eq(String.class)))
                .thenThrow(new RestClientException("Connection timeout"));
        PlanListXML result = providerService.fetchEvents();

        assertNull(result);
    }
}