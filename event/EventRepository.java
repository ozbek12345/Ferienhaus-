package de.elbtalgenuss.event;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Streamable;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends Catalog<Event> {

    Sort DEFAULT_SORT = Sort.sort(Event.class).by(Event::getId).descending();

	/**
	 * Retrieves a streamable collection of events filtered by their type.
	 *
	 * @param eventType the type of events to retrieve
	 * @param sort      the sorting criteria to apply
	 * @return a streamable collection of events matching the specified type
	 */
    Streamable<Event> findByEventType(Event.EventType eventType, Sort sort);

	List<Event> findByOwner(String owner);

	Page<Event> findByStartDateBeforeAndEndDateAfterOrStartDateAfter(
			LocalDateTime now1, LocalDateTime now2, LocalDateTime now3, Pageable pageable);

	Page<Event> findByNameContainingIgnoreCase(
			String nameQuery,
			Pageable pageable
	);

	@Query("SELECT e FROM Event e WHERE e.startDate <= :endOfDay AND e.endDate >= :startOfDay")
	Page<Event> findByDateRange(
			@Param("startOfDay") LocalDateTime startOfDay,
			@Param("endOfDay") LocalDateTime endOfDay,
			Pageable pageable
	);

	@Query("SELECT e FROM Event e WHERE e.eventType = :eventType")
	Page<Event> findByType(@Param("eventType") Event.EventType eventType, Pageable pageable);

	@Query("SELECT e FROM Event e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
			"AND e.startDate <= :endOfDay AND e.endDate >= :startOfDay AND e.eventType = :eventType")
	Page<Event> findByNameContainingIgnoreCaseAndDateRangeAndType(
			@Param("query") String query,
			@Param("startOfDay") LocalDateTime startOfDay,
			@Param("endOfDay") LocalDateTime endOfDay,
			@Param("eventType") Event.EventType eventType,
			Pageable pageable
	);

	@Query("SELECT e FROM Event e WHERE e.eventType = :eventType AND e.startDate <= :endOfDay AND e.endDate >= :startOfDay")
	Page<Event> findByDateRangeAndType(
			@Param("startOfDay") LocalDateTime startOfDay,
			@Param("endOfDay") LocalDateTime endOfDay,
			@Param("eventType") Event.EventType eventType,
			Pageable pageable
	);

	@Query("SELECT e FROM Event e WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :query, '%')) AND e.eventType = :eventType")
	Page<Event> findByNameContainingIgnoreCaseAndType(
			@Param("query") String query,
			@Param("eventType") Event.EventType eventType,
			Pageable pageable
	);

	Page<Event> findAll(Pageable pageable);

	/**
	 * Retrieves a streamable collection of events filtered by their type,
	 * using the {@link #DEFAULT_SORT} for sorting.
	 *
	 * @param eventType the type of events to retrieve
	 * @return a streamable collection of events matching the specified type
	 */
    default Streamable<Event> findByEventType(Event.EventType eventType) {
        return findByEventType(eventType, DEFAULT_SORT);
    }
	@Query("SELECT e FROM Event e WHERE e.startDate > :now")
	Page<Event> findByStartDateAfter(@Param("now") LocalDateTime now, Pageable pageable);

}
