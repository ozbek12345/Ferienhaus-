package de.elbtalgenuss.event;

import org.salespointframework.catalog.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
public class EventController {

	private static final Logger LOG = LoggerFactory.getLogger(EventController.class);

	private static final String REDIRECT_EVENTS = "redirect:/events";
	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	@GetMapping("/events")
	public String events(
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "6") int size,
		@RequestParam(required = false) String query,
		@RequestParam(required = false) String date,
		@RequestParam(required = false) String sort,
		@RequestParam(required = false) String eventType,
		Model model,
		RedirectAttributes redirectAttributes) {
		Pageable pageable = PageRequest.of(page, size);

		if (sort != null && !List.of("low", "high").contains(sort.toLowerCase())) {
			sort = null;
		}

		Event.EventType parsedEventType = null;
		if (eventType != null && !eventType.isBlank()) {
			try {
				parsedEventType = Event.EventType.valueOf(eventType.toUpperCase());
			} catch (IllegalArgumentException e) {
				redirectAttributes.addFlashAttribute("error", String.format("Invalid event type: %s", eventType));
				return REDIRECT_EVENTS;
			}
		}

		LocalDate parsedDate = null;
		if (date != null && !date.isBlank()) {
			try {
				parsedDate = LocalDate.parse(date);
			} catch (DateTimeParseException e) {
				redirectAttributes.addFlashAttribute("error", String.format("Invalid date format: %s", date));
				return REDIRECT_EVENTS;
			}
		}

		Page<Event> eventsPage = eventService.searchAndFilterEvents(query, parsedDate, sort, parsedEventType, pageable);
		List<Event> events = eventsPage.getContent();

		model.addAttribute("events", events);
		model.addAttribute("eventsPage", eventsPage);
		model.addAttribute("query", query);
		model.addAttribute("date", date);
		model.addAttribute("sort", sort);
		model.addAttribute("eventType", eventType);

		return "events";
	}

	@GetMapping("/events/{id}")
	String detail(@PathVariable("id") Product.ProductIdentifier id, Model model) {
		Event event = eventService.getEventById(id)
			.orElseThrow(() -> new IllegalArgumentException("Event not found!"));

		if (event.getLocation() == null) {
			throw new IllegalArgumentException("Event location is missing!");
		}

		model.addAttribute("event", event);
		model.addAttribute("location", event.getLocation());
		return "event";
	}

	@GetMapping("/events/create")
	@PreAuthorize("hasRole('EVENTEMPLOYEES')")
	public String createEventForm(Model model) {
		model.addAttribute("eventForm", new EventForm());
		return "save_event";
	}

	@GetMapping("/events/edit/{id}")
	@PreAuthorize("hasRole('EVENTEMPLOYEES')")
	public String editEventForm(@PathVariable("id") Product.ProductIdentifier id, Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		Event event = eventService.getEventById(id)
			.orElseThrow(() -> new IllegalArgumentException("Event not found!"));

		if (!event.getOwner().equals(auth.getName())) {
			LOG.info("Owner: {}, Authenticated: {}", event.getOwner(), auth.getName());
			throw new AccessDeniedException("You do not have permission to edit this event.");
		}

		EventForm form = eventService.convertToEventForm(event);
		model.addAttribute("eventForm", form);
		return "save_event";
	}

	@PostMapping("/events/save")
	@PreAuthorize("hasRole('EVENTEMPLOYEES')")
	public String saveEvent(@ModelAttribute EventForm eventForm, RedirectAttributes redirectAttributes, Model model) {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			eventForm.setOwner(auth.getName());

			if (eventForm.getCapacity() < 1) {
				throw new IllegalArgumentException("Capacity must be at least 1.");
			}

			eventService.saveOrUpdateEvent(eventForm);

		} catch (IllegalArgumentException e) {
			LOG.error("Validation error: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/events/create";
		} catch (IOException e) {
			LOG.error("IO error: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("error", "Location could not be verified. Please check the address.");
			return "redirect:/events/create";
		}

		return REDIRECT_EVENTS;
	}

	@GetMapping("/my-events")
	@PreAuthorize("hasRole('EVENTEMPLOYEES')")
	public String myEvents(Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth.getName();
		List<Event> events = eventService.getEventsByOwner(username);
		model.addAttribute("events", events);
		return "my_events";
	}

	@PostMapping("/events/delete/{id}")
	@PreAuthorize("hasRole('EVENTEMPLOYEES')")
	public String deleteEvent(@PathVariable("id") Product.ProductIdentifier id) {
		eventService.deleteEventById(id);
		return "redirect:/my-events";
	}
}
