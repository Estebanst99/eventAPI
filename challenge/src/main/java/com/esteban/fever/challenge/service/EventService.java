package com.esteban.fever.challenge.service;

import com.esteban.fever.challenge.dto.EventDetail;
import com.esteban.fever.challenge.dto.EventListResponse;
import com.esteban.fever.challenge.dto.EventResponse;
import com.esteban.fever.challenge.dto.ZoneResponse;
import com.esteban.fever.challenge.dto.external.BasePlanXML;
import com.esteban.fever.challenge.dto.external.PlanListXML;
import com.esteban.fever.challenge.dto.external.PlanXML;
import com.esteban.fever.challenge.dto.external.ZoneXML;
import com.esteban.fever.challenge.entity.Event;
import com.esteban.fever.challenge.entity.Zone;
import com.esteban.fever.challenge.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;


    /**
     * Busca eventos por rango de fechas.
     *
     * @param startsAtInstant Timestamp
     * @param endsAtInstant Timestamp
     * @return Response con lista de eventos
     */
    @Transactional(readOnly = true)
    public EventListResponse searchEvents(Instant startsAtInstant, Instant endsAtInstant) {
        log.info("Searching events from {} to {} ", startsAtInstant, endsAtInstant);

        LocalDateTime startsAt = startsAtInstant.atZone(ZoneOffset.UTC).toLocalDateTime();
        LocalDateTime endsAt   = endsAtInstant.atZone(ZoneOffset.UTC).toLocalDateTime();

        log.debug("Date range: {} to {}", startsAt, endsAt);

       //Query con index (es mas rapido)
        List<Event> events = eventRepository.findByDateRange(startsAt, endsAt);

        log.info("Found {} events in date range", events.size());

        //Map entities to DTO
        List<EventResponse> eventResponses = events.stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());

        return EventListResponse.builder()
                .events(eventResponses)
                .build();
    }

    /**
     * Sincroniza eventos desde el provider XML.
     * <p>
     * SyncService cada 5 minutos.
     * <p>
     * Si evento existe en DB → UPDATE
     * Si evento NO existe → INSERT
     * <p>
     * Solo eventos con sell_mode="online"
     *
     * @param planListXML parseado del provider
     * @return Número de eventos procesados
     */
    @Transactional
    public int syncEventsFromProvider(PlanListXML planListXML) {
        if (planListXML == null || planListXML.getOutput() == null) {
            log.warn("Received null plan list from provider");
            return 0;
        }

        List<BasePlanXML> basePlans = planListXML.getOutput().getBasePlans();
        if (basePlans == null || basePlans.isEmpty()) {
            log.warn("No plans found in provider data");
            return 0;
        }

        int processedCount = 0;

        for (BasePlanXML basePlan : basePlans) {

            //EST: solo online sell_mode
            if (!"online".equalsIgnoreCase(basePlan.getSellMode())) {
                log.debug("Skipping base plan with sell_mode: {}", basePlan.getSellMode());
                continue;
            }

            if (basePlan.getPlans() == null || basePlan.getPlans().isEmpty()) {
                log.warn("Base plan {} has no plans", basePlan.getBasePlanId());
                continue;
            }

            for (PlanXML plan : basePlan.getPlans()) {
                try {
                    upsertEvent(basePlan, plan);
                    processedCount++;

                } catch (Exception e) {
                    log.error("Failed to process event base_id={}, event_id={}: {}", basePlan.getBasePlanId(),
                            plan.getPlanId(),
                            e.getMessage());
                }
            }
        }
        log.info("Sync completed: {} events processed", processedCount);
        return processedCount;
    }

    /**
     * Insert/Update an event in the database.
     *
     * @param basePlan
     * @param plan
     */
    private void upsertEvent(BasePlanXML basePlan, PlanXML plan) {

        Integer baseEventId = basePlan.getBasePlanId();
        Integer eventId = plan.getPlanId();

        Optional<Event> existingOpt = eventRepository
                .findByBaseEventIdAndEventId(baseEventId, eventId);

        Event event;
        if (existingOpt.isPresent()) {
            // if exists -> update
            event = existingOpt.get();
            log.debug("Updating existing event: base_id={}, event_id={}",
                    baseEventId, eventId);
        } else {
            // if don't exist -> create new
            event = new Event();
            event.setBaseEventId(baseEventId);
            event.setEventId(eventId);
            log.debug("Creating new event: base_id={}, event_id={}",
                    baseEventId, eventId);
        }

        // Map fields from XML to entity
        event.setTitle(basePlan.getTitle());
        event.setOrganizerCompanyId(basePlan.getOrganizerCompanyId());
        event.setStartsAt(parseDateTime(plan.getPlanStartDate()));
        event.setEndsAt(parseDateTime(plan.getPlanEndDate()));
        event.setSellFrom(parseDateTime(plan.getSellFrom()));
        event.setSellTo(parseDateTime(plan.getSellTo()));
        event.setSoldOut(parseBoolean(plan.getSoldOut()));

        //Remove old zones
        event.clearZones();

        //Add new zones
        if (plan.getZones() != null) {
            for (ZoneXML zoneXml : plan.getZones()) {
                Zone zone = new Zone();
                zone.setZoneId(zoneXml.getZoneId());
                zone.setCapacity(zoneXml.getCapacity());
                zone.setPrice(zoneXml.getPrice());
                zone.setName(zoneXml.getName());
                zone.setNumbered(parseBoolean(zoneXml.getNumbered()));

                event.addZone(zone);
            }
        }
        eventRepository.save(event);
    }

    /**
     * Parse string to LocalDateTime, fallback to now on error
     * @param dateTimeStr
     * @return
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isBlank()) {
            log.warn("Empty datetime string, using current time");
            return LocalDateTime.now();
        }

        try {
            return LocalDateTime.parse(dateTimeStr, ISO_FORMATTER);
        } catch (DateTimeParseException e) {
            log.error("Failed to parse datetime: '{}', using current time", dateTimeStr);
            return LocalDateTime.now();
        }
    }


    /**
     * Parse string to boolean ("true"/"false")
     * @param value
     * @return
     */
    private Boolean parseBoolean(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        return "true".equalsIgnoreCase(value.trim());
    }


    /**
     * Mapea Event (entity) to EventResponse (DTO).
     *
     * @param event Entity de base de datos
     * @return DTO para JSON response
     */
    private EventResponse mapEntityToResponse(Event event) {
        //EST: Maybe not need zones to be mapped
        //EST: Maybe a better mapping would be better, take a look to MapStruct
        List<ZoneResponse> zones = event.getZones().stream()
                .map(zone -> ZoneResponse.builder()
                        .zoneId(zone.getZoneId())
                        .capacity(zone.getCapacity())
                        .price(zone.getPrice())
                        .name(zone.getName())
                        .numbered(zone.getNumbered())
                        .build())
                .collect(Collectors.toList());

        EventDetail eventDetail = EventDetail.builder()
                .eventId(event.getEventId())
                .eventStartDate(formatDateTime(event.getStartsAt()))
                .eventEndDate(formatDateTime(event.getEndsAt()))
                .sellFrom(formatDateTime(event.getSellFrom()))
                .sellTo(formatDateTime(event.getSellTo()))
                .soldOut(event.getSoldOut())
                .zones(zones)
                .build();

        return EventResponse.builder()
                .baseEventId(event.getBaseEventId())
                .sellMode("online")
                .title(event.getTitle())
                .organizerCompanyId(event.getOrganizerCompanyId())
                .event(eventDetail)
                .build();
    }


    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(ISO_FORMATTER);
    }
}
