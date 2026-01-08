package com.esteban.fever.challenge.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity Event
 * Relationships:
 * - one event many zones (One-to-Many)
 */
@Entity
@Table(
        name = "events",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_event_unique",
                        columnNames = {"base_event_id", "event_id"}
                )
        },
        indexes = {
                @Index(name = "idx_events_starts_at", columnList = "starts_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "base_event_id", nullable = false)
    private Integer baseEventId;

    @Column(name = "event_id", nullable = false)
    private Integer eventId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "organizer_company_id")
    private Integer organizerCompanyId;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @Column(name = "sell_from", nullable = false)
    private LocalDateTime sellFrom;

    @Column(name = "sell_to", nullable = false)
    private LocalDateTime sellTo;

    @Column(name = "sold_out", nullable = false)
    private Boolean soldOut = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(
            mappedBy = "event",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )

    @Builder.Default
    private List<Zone> zones = new ArrayList<>();

    public void addZone(Zone zone) {
        zones.add(zone);
        zone.setEvent(this);
    }

    public void removeZone(Zone zone) {
        zones.remove(zone);
        zone.setEvent(null);
    }

    public void clearZones() {
        zones.forEach(zone -> zone.setEvent(null));
        zones.clear();
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
