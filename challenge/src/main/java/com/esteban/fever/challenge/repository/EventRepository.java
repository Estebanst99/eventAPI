package com.esteban.fever.challenge.repository;

import com.esteban.fever.challenge.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("""
        SELECT e FROM Event e 
        WHERE e.startsAt >= :startsAt 
        AND e.startsAt < :endsAt
        ORDER BY e.startsAt ASC
        """)
    List<Event> findByDateRange(
            @Param("startsAt") LocalDateTime startsAt,
            @Param("endsAt") LocalDateTime endsAt
    );


    Optional<Event> findByBaseEventIdAndEventId(
            Integer baseEventId,
            Integer eventId
    );
}
