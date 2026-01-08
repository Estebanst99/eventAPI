package com.esteban.fever.challenge.service;

import com.esteban.fever.challenge.dto.external.PlanListXML;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SyncService {

    private final ProviderService providerService;
    private final EventService eventService;

    /**
     * Sync inicial al arrancar la aplicación.
     * Se ejecuta solo una vez cuando app termina de inicializar.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("Application started - Running initial sync");
        syncEvents();
    }

    /**
     * Sync cada X mins.
     */
    @Scheduled(fixedDelayString = "${sync.interval}")
    public void scheduledSync() {
        log.info("Starting scheduled sync");
        syncEvents();
    }

    /**
     * Sincroniza eventos desde el provider externo.
     * Fetch data from provider
     * Parse and save to DB
     * If fails log error, don't stop the application
     */
    private void syncEvents() {

        try {
            log.info("Syncing events");
            PlanListXML planList = providerService.fetchEvents();

            if (planList == null) {
                log.error("No events found");
                return;
            }
            log.info("Syncing events to database");
            int syncedCount = eventService.syncEventsFromProvider(planList);
            log.info("Sync completed successfully");
            log.info("Total events synced: {}", syncedCount);

        }catch (Exception e) {
            log.error("Error during sync: {}", e.getMessage());
            log.info("Application will continue using cached data");
        }
    }
}
