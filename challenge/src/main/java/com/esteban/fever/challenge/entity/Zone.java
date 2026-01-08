package com.esteban.fever.challenge.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity Zone.
 * Relationships:
 * A Zone belongs to an Event. (Many-to-One)
 */
@Entity
@Table(
        name = "zones",
        indexes = {
                @Index(name = "idx_zones_event_id", columnList = "event_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "zone_id", nullable = false)
    private Integer zoneId;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "numbered", nullable = false)
    private Boolean numbered;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Zone)) return false;
        Zone zone = (Zone) o;
        return id != null && id.equals(zone.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
