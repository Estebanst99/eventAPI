package com.esteban.fever.challenge.service;

import com.esteban.fever.challenge.dto.external.PlanListXML;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.context.event.ApplicationReadyEvent;

import static org.mockito.Mockito.*;

class SyncServiceTest {
    @Mock
    private ProviderService providerService;

    @Mock
    private EventService eventService;

    @Mock
    private ApplicationReadyEvent applicationReadyEvent;

    @InjectMocks
    private SyncService syncService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void onApplicationReady_ExecutesSync() {
        PlanListXML planListXML = new PlanListXML();
        when(providerService.fetchEvents()).thenReturn(planListXML);
        when(eventService.syncEventsFromProvider(planListXML)).thenReturn(5);

        syncService.onApplicationReady();

        verify(providerService, timeout(10000).times(1)).fetchEvents();
        verify(eventService, timeout(10000).times(1)).syncEventsFromProvider(planListXML);
    }

    @Test
    void onApplicationReady_NullProviderResponse_HandlesGracefully() {
        when(providerService.fetchEvents()).thenReturn(null);

        syncService.onApplicationReady();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, never()).syncEventsFromProvider(any());
    }

    @Test
    void onApplicationReady_ProviderThrowsException_HandlesGracefully() {

        when(providerService.fetchEvents()).thenThrow(new RuntimeException("Provider error"));

        syncService.onApplicationReady();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, never()).syncEventsFromProvider(any());
    }

    @Test
    void onApplicationReady_EventServiceThrowsException_HandlesGracefully() {
        PlanListXML planListXML = new PlanListXML();
        when(providerService.fetchEvents()).thenReturn(planListXML);
        when(eventService.syncEventsFromProvider(planListXML))
                .thenThrow(new RuntimeException("Database error"));

        syncService.onApplicationReady();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, times(1)).syncEventsFromProvider(planListXML);
    }

    @Test
    void scheduledSync_Success_ExecutesSync() {
        PlanListXML planListXML = new PlanListXML();
        when(providerService.fetchEvents()).thenReturn(planListXML);
        when(eventService.syncEventsFromProvider(planListXML)).thenReturn(10);

        syncService.scheduledSync();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, times(1)).syncEventsFromProvider(planListXML);
    }

    @Test
    void scheduledSync_NullProviderResponse_HandlesGracefully() {

        when(providerService.fetchEvents()).thenReturn(null);

        syncService.scheduledSync();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, never()).syncEventsFromProvider(any());
    }

    @Test
    void scheduledSync_ProviderThrowsException_HandlesGracefully() {
        when(providerService.fetchEvents()).thenThrow(new RuntimeException("Network error"));

        syncService.scheduledSync();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, never()).syncEventsFromProvider(any());
    }

    @Test
    void scheduledSync_EventServiceThrowsException_HandlesGracefully() {
        PlanListXML planListXML = new PlanListXML();
        when(providerService.fetchEvents()).thenReturn(planListXML);
        when(eventService.syncEventsFromProvider(planListXML))
                .thenThrow(new RuntimeException("Database connection lost"));

        syncService.scheduledSync();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, times(1)).syncEventsFromProvider(planListXML);
    }

    @Test
    void scheduledSync_ZeroEventsSynced_CompletesSuccessfully() {
        PlanListXML planListXML = new PlanListXML();
        when(providerService.fetchEvents()).thenReturn(planListXML);
        when(eventService.syncEventsFromProvider(planListXML)).thenReturn(0);

        syncService.scheduledSync();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, times(1)).syncEventsFromProvider(planListXML);
    }

    @Test
    void scheduledSync_LargeEventCount_CompletesSuccessfully() {
        PlanListXML planListXML = new PlanListXML();
        when(providerService.fetchEvents()).thenReturn(planListXML);
        when(eventService.syncEventsFromProvider(planListXML)).thenReturn(1000);

        syncService.scheduledSync();

        verify(providerService, times(1)).fetchEvents();
        verify(eventService, times(1)).syncEventsFromProvider(planListXML);
    }

    @Test
    void onApplicationReady_SyncFails_ApplicationContinues() {
        when(providerService.fetchEvents()).thenThrow(new RuntimeException("Total failure"));

        syncService.onApplicationReady();

        verify(providerService, times(1)).fetchEvents();
    }

}