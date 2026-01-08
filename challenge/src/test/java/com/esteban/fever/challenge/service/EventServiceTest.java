package com.esteban.fever.challenge.service;

import com.esteban.fever.challenge.dto.EventListResponse;
import com.esteban.fever.challenge.dto.external.BasePlanXML;
import com.esteban.fever.challenge.dto.external.PlanListXML;
import com.esteban.fever.challenge.dto.external.PlanXML;
import com.esteban.fever.challenge.dto.external.ZoneXML;
import com.esteban.fever.challenge.entity.Event;
import com.esteban.fever.challenge.entity.Zone;
import com.esteban.fever.challenge.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private PlanListXML planListXML;
    private BasePlanXML basePlanXML;
    private PlanXML planXML;

    @BeforeEach
    void setUp() {

        planListXML = new PlanListXML();
        basePlanXML = new BasePlanXML();
        planXML = new PlanXML();
    }

    @Test
    void syncEventsFromProvider_NullPlanList_ReturnsZero() {
        int result = eventService.syncEventsFromProvider(null);

        assertThat(result).isZero();
        verify(eventRepository, never()).findByBaseEventIdAndEventId(anyInt(), anyInt());
    }

    @Test
    void syncEventsFromProvider_NullOutput_ReturnsZero() {
        planListXML.setOutput(null);

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isZero();
        verify(eventRepository, never()).findByBaseEventIdAndEventId(anyInt(), anyInt());
    }

    @Test
    void syncEventsFromProvider_EmptyBasePlans_ReturnsZero() {
        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(new ArrayList<>());
        planListXML.setOutput(output);

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isZero();
    }

    @Test
    void syncEventsFromProvider_NonOnlineSellMode_SkipsEvent() {
        basePlanXML.setSellMode("offline");
        basePlanXML.setBasePlanId(1);

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isZero();
        verify(eventRepository, never()).findByBaseEventIdAndEventId(anyInt(), anyInt());
    }

    @Test
    void syncEventsFromProvider_NullPlans_SkipsBasePlan() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(1);
        basePlanXML.setPlans(null);

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isZero();
    }

    @Test
    void syncEventsFromProvider_NewEvent_CreatesEvent() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Test Event");
        basePlanXML.setOrganizerCompanyId(200);

        planXML.setPlanId(300);
        planXML.setPlanStartDate("2024-12-10T20:00:00");
        planXML.setPlanEndDate("2024-12-10T23:00:00");
        planXML.setSellFrom("2024-11-01T00:00:00");
        planXML.setSellTo("2024-12-09T23:59:59");
        planXML.setSoldOut("false");
        planXML.setZones(new ArrayList<>());

        basePlanXML.setPlans(List.of(planXML));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        when(eventRepository.findByBaseEventIdAndEventId(100, 300))
                .thenReturn(Optional.empty());

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isEqualTo(1);

        ArgumentCaptor<Event> eventCaptor = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).findByBaseEventIdAndEventId(100, 300);
        verify(eventRepository, times(1)).save(any(Event.class));

    }

    @Test
    void syncEventsFromProvider_ExistingEvent_UpdatesEvent() {
        Event existingEvent = new Event();
        existingEvent.setBaseEventId(100);
        existingEvent.setEventId(300);
        existingEvent.setTitle("Old Title");

        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Updated Title");
        basePlanXML.setOrganizerCompanyId(200);

        planXML.setPlanId(300);
        planXML.setPlanStartDate("2024-12-10T20:00:00");
        planXML.setPlanEndDate("2024-12-10T23:00:00");
        planXML.setSellFrom("2024-11-01T00:00:00");
        planXML.setSellTo("2024-12-09T23:59:59");
        planXML.setSoldOut("true");
        planXML.setZones(new ArrayList<>());

        basePlanXML.setPlans(List.of(planXML));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        when(eventRepository.findByBaseEventIdAndEventId(100, 300))
                .thenReturn(Optional.of(existingEvent));

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isEqualTo(1);
        assertThat(existingEvent.getTitle()).isEqualTo("Updated Title");
        assertThat(existingEvent.getSoldOut()).isTrue();
        verify(eventRepository, times(1)).save(existingEvent);

    }

    @Test
    void syncEventsFromProvider_WithZones_ProcessesZones() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Test Event");
        basePlanXML.setOrganizerCompanyId(200);

        ZoneXML zone1 = new ZoneXML();
        zone1.setZoneId(1);
        zone1.setCapacity(100);
        zone1.setPrice(BigDecimal.valueOf(50.0));
        zone1.setName("VIP");
        zone1.setNumbered("true");

        ZoneXML zone2 = new ZoneXML();
        zone2.setZoneId(2);
        zone2.setCapacity(200);
        zone2.setPrice(BigDecimal.valueOf(30.0));
        zone2.setName("General");
        zone2.setNumbered("false");

        planXML.setPlanId(300);
        planXML.setPlanStartDate("2024-12-10T20:00:00");
        planXML.setPlanEndDate("2024-12-10T23:00:00");
        planXML.setSellFrom("2024-11-01T00:00:00");
        planXML.setSellTo("2024-12-09T23:59:59");
        planXML.setSoldOut("false");
        planXML.setZones(List.of(zone1, zone2));

        basePlanXML.setPlans(List.of(planXML));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        Event existingEvent = new Event();
        existingEvent.setBaseEventId(100);
        existingEvent.setEventId(300);

        when(eventRepository.findByBaseEventIdAndEventId(100, 300))
                .thenReturn(Optional.of(existingEvent));

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isEqualTo(1);
        assertThat(existingEvent.getZones()).hasSize(2);

        Zone firstZone = existingEvent.getZones().get(0);
        assertThat(firstZone.getZoneId()).isEqualTo(1);
        assertThat(firstZone.getName()).isEqualTo("VIP");
        assertThat(firstZone.getNumbered()).isTrue();
        verify(eventRepository, times(1)).save(existingEvent);

    }

    @Test
    void syncEventsFromProvider_MultipleEvents_ProcessesAll() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Test Event");
        basePlanXML.setOrganizerCompanyId(200);

        PlanXML plan1 = createPlan(300);
        PlanXML plan2 = createPlan(301);
        PlanXML plan3 = createPlan(302);

        basePlanXML.setPlans(List.of(plan1, plan2, plan3));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        when(eventRepository.findByBaseEventIdAndEventId(anyInt(), anyInt()))
                .thenReturn(Optional.empty());

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isEqualTo(3);
        verify(eventRepository, times(3)).findByBaseEventIdAndEventId(anyInt(), anyInt());
        verify(eventRepository, times(3)).save(any(Event.class));

    }

    @Test
    void syncEventsFromProvider_InvalidDate_UsesCurrentTime() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Test Event");

        planXML.setPlanId(300);
        planXML.setPlanStartDate("invalid-date");
        planXML.setPlanEndDate("2024-12-10T23:00:00");
        planXML.setSellFrom("2024-11-01T00:00:00");
        planXML.setSellTo("2024-12-09T23:59:59");
        planXML.setSoldOut("false");
        planXML.setZones(new ArrayList<>());

        basePlanXML.setPlans(List.of(planXML));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        Event event = new Event();
        when(eventRepository.findByBaseEventIdAndEventId(100, 300))
                .thenReturn(Optional.of(event));

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isEqualTo(1);
        assertThat(event.getStartsAt()).isNotNull();
        verify(eventRepository, times(1)).save(any(Event.class));

    }

    @Test
    void syncEventsFromProvider_NullAndEmptyDates_UsesCurrentTime() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Test Event");

        planXML.setPlanId(300);
        planXML.setPlanStartDate(null);
        planXML.setPlanEndDate("");
        planXML.setSellFrom("   ");
        planXML.setSellTo("2024-12-09T23:59:59");
        planXML.setSoldOut("false");
        planXML.setZones(new ArrayList<>());

        basePlanXML.setPlans(List.of(planXML));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        Event event = new Event();
        when(eventRepository.findByBaseEventIdAndEventId(100, 300))
                .thenReturn(Optional.of(event));

        int result = eventService.syncEventsFromProvider(planListXML);

        assertThat(result).isEqualTo(1);
        assertThat(event.getStartsAt()).isNotNull();
        assertThat(event.getEndsAt()).isNotNull();
        assertThat(event.getSellFrom()).isNotNull();
        verify(eventRepository, times(1)).save(any(Event.class));

    }

    @Test
    @DisplayName("Should handle exception during event processing")
    void syncEventsFromProvider_ExceptionDuringProcessing_ContinuesWithOtherEvents() {
        basePlanXML.setSellMode("online");
        basePlanXML.setBasePlanId(100);
        basePlanXML.setTitle("Test Event");

        PlanXML plan1 = createPlan(300);
        PlanXML plan2 = createPlan(301);

        basePlanXML.setPlans(List.of(plan1, plan2));

        PlanListXML.Output output = new PlanListXML.Output();
        output.setBasePlans(List.of(basePlanXML));
        planListXML.setOutput(output);

        when(eventRepository.findByBaseEventIdAndEventId(100, 300))
                .thenThrow(new RuntimeException("Database error"));
        when(eventRepository.findByBaseEventIdAndEventId(100, 301))
                .thenReturn(Optional.empty());

        int result = eventService.syncEventsFromProvider(planListXML);

        // Only one successful
        assertThat(result).isEqualTo(1);
        verify(eventRepository, times(2)).findByBaseEventIdAndEventId(anyInt(), anyInt());
        verify(eventRepository, times(1)).save(any(Event.class));


    }

    @Test
    void searchEvents_ReturnsMappedEvents() {
        Instant start = Instant.parse("2024-01-01T00:00:00Z");
        Instant end   = Instant.parse("2024-12-31T00:00:00Z");

        Event event = new Event();
        event.setEventId(1);
        event.setBaseEventId(100);
        event.setTitle("Test Event");
        event.setOrganizerCompanyId(50);
        event.setStartsAt(LocalDateTime.of(2024, 6, 1, 20, 0));
        event.setEndsAt(LocalDateTime.of(2024, 6, 1, 22, 0));
        event.setSellFrom(LocalDateTime.of(2024, 5, 1, 0, 0));
        event.setSellTo(LocalDateTime.of(2024, 5, 31, 23, 59));
        event.setSoldOut(false);

        when(eventRepository.findByDateRange(any(), any()))
                .thenReturn(List.of(event));

        EventListResponse response = eventService.searchEvents(start, end);

        assertThat(response.getEvents()).hasSize(1);
        assertThat(response.getEvents().get(0).getTitle()).isEqualTo("Test Event");
    }

    private PlanXML createPlan(int planId) {
        PlanXML plan = new PlanXML();
        plan.setPlanId(planId);
        plan.setPlanStartDate("2024-12-10T20:00:00");
        plan.setPlanEndDate("2024-12-10T23:00:00");
        plan.setSellFrom("2024-11-01T00:00:00");
        plan.setSellTo("2024-12-09T23:59:59");
        plan.setSoldOut("false");
        plan.setZones(new ArrayList<>());
        return plan;
    }

    }