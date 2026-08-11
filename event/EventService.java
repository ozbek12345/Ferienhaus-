package de.elbtalgenuss.event;

import de.elbtalgenuss.location.Location;
import de.elbtalgenuss.location.LocationService;
import de.elbtalgenuss.fileupload.FileUploadService;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EventService {

	private static final Logger LOG = LoggerFactory.getLogger(EventService.class);

	private final EventRepository eventRepository;
	private final LocationService locationService;
	private final FileUploadService fileUploadService;

	@Autowired
	public EventService(EventRepository eventRepository, LocationService locationService, FileUploadService fileUploadService) {
		this.eventRepository = eventRepository;
		this.locationService = locationService;
		this.fileUploadService = fileUploadService;
	}

	public Streamable<Event> getAllEvents() {
		return eventRepository.findAll();
	}

	public Optional<Event> getEventById(Product.ProductIdentifier id) {
		return eventRepository.findById(id);
	}

	public Location prepareLocation(String address) {
		String regex = "^(.*)\\s(\\d+),\\s(\\d{5})$";
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(address);

		if (matcher.matches()) {
			String street = matcher.group(1).trim();
			String streetNumber = matcher.group(2).trim();
			String zipCode = matcher.group(3).trim();
			return locationService.setLocation(street, streetNumber, zipCode);
		} else {
			throw new IllegalArgumentException("Invalid address format. Expected format: 'Street 32, 01159'");
		}
	}

	public SmallEvent createSmallEvent(String name, String description, String thumbnail, LocalDateTime startDate, LocalDateTime endDate, String address, boolean isRecurring, String owner) {
		Location location = prepareLocation(address);
		return new SmallEvent(name, description, thumbnail, startDate, endDate, location, isRecurring, owner);
	}

	public BigEvent createBigEvent(String name, String description, String thumbnail, LocalDateTime startDate, LocalDateTime endDate, String address, int capacity, Money price, String owner) {
		if (capacity <= 0) {
			throw new IllegalArgumentException("Capacity must be greater than 0");
		}
		if (price.isLessThanOrEqualTo(Money.of(0, price.getCurrency()))) {
			throw new IllegalArgumentException("Price must be greater than 0");
		}
		Location location = prepareLocation(address);
		return new BigEvent(name, description, thumbnail, startDate, endDate, location, capacity, price, owner);
	}

	public Event saveEvent(Event event) {
		return eventRepository.save(event);
	}

	public Event updateEvent(Event existingEvent, EventForm eventForm) {
		if (existingEvent == null || eventForm == null) {
			throw new IllegalArgumentException("Event and EventForm must not be null");
		}

		existingEvent.setName(eventForm.getName());
		existingEvent.setDescription(eventForm.getDescription());
		existingEvent.setThumbnail(eventForm.getThumbnail());
		existingEvent.setStartDate(eventForm.getStartDate());
		existingEvent.setEndDate(eventForm.getEndDate());

		if (eventForm.getLocation() != null) {
			Location updatedLocation = prepareLocation(eventForm.getLocation());
			existingEvent.setLocation(updatedLocation);
		}

		if (existingEvent instanceof SmallEvent smallEvent) {
			smallEvent.setRecurring(eventForm.getIsRecurring());
		} else if (existingEvent instanceof BigEvent bigEvent) {
			bigEvent.setCapacity(eventForm.getCapacity());
			bigEvent.setPrice(Money.of(eventForm.getPrice(), "EUR"));
		}

		return saveEvent(existingEvent);
	}

	public EventForm convertToEventForm(Event event) {
		EventForm form = new EventForm();
		form.setId(event.getId());
		form.setName(event.getName());
		form.setDescription(event.getDescription());
		form.setThumbnail(event.getThumbnail());
		form.setStartDate(event.getStartDate());
		form.setEndDate(event.getEndDate());
		form.setOwner(event.getOwner());

		Location location = event.getLocation();
		if (location != null) {
			String address = String.format("%s %s, %s",
				location.getStreetName(),
				location.getHouseNumber(),
				location.getZipCode());
			form.setLocation(address);
		}

		form.setEventType(event.getEventType());
		if (event instanceof BigEvent bigEvent) {
			form.setCapacity(bigEvent.getCapacity());
			Money price = Money.from(bigEvent.getPrice());
			form.setPrice(price.getNumber().doubleValueExact());
		} else if (event instanceof SmallEvent smallEvent) {
			form.setRecurring(smallEvent.isRecurring());
		}

		return form;
	}

	public void saveOrUpdateEvent(EventForm eventForm) throws IOException {
		try {
			prepareLocation(eventForm.getLocation());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Invalid location: " + e.getMessage());
		}

		MultipartFile thumbnailFile = eventForm.getThumbnailFile();
		if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
			Long imageId = fileUploadService.uploadFile(thumbnailFile, eventForm.getOwner());
			String filePath = fileUploadService.getFilePath(imageId);
			eventForm.setThumbnail(filePath);
		}

		if (eventForm.getId() != null) {
			Event existingEvent = getEventById(eventForm.getId())
				.orElseThrow(() -> new IllegalArgumentException("Event not found with ID: " + eventForm.getId()));

			if (!existingEvent.getOwner().equals(eventForm.getOwner())) {
				throw new IllegalArgumentException("Cannot change the owner of an event.");
			}

			updateEvent(existingEvent, eventForm);

		} else {
			if (eventForm.getEventType() == Event.EventType.BIG) {
				saveEvent(createBigEvent(
					eventForm.getName(),
					eventForm.getDescription(),
					eventForm.getThumbnail(),
					eventForm.getStartDate(),
					eventForm.getEndDate(),
					eventForm.getLocation(),
					eventForm.getCapacity(),
					Money.of(eventForm.getPrice(), "EUR"),
					eventForm.getOwner()
				));
			} else {
				saveEvent(createSmallEvent(
					eventForm.getName(),
					eventForm.getDescription(),
					eventForm.getThumbnail(),
					eventForm.getStartDate(),
					eventForm.getEndDate(),
					eventForm.getLocation(),
					eventForm.getIsRecurring(),
					eventForm.getOwner()
				));
			}
		}
	}

	public void deleteEvent(Event event) {
		eventRepository.delete(event);
	}

	public List<Event> getEventsWithinRadius(String address, double radiusInKm) {
		Location targetLocation = prepareLocation(address);

		double targetLatitude = targetLocation.getLatitude();
		double targetLongitude = targetLocation.getLongitude();

		return eventRepository.findAll().stream()
			.filter(event -> {
				Location location = event.getLocation();
				if (location != null && location.getLatitude() != null && location.getLongitude() != null) {
					double distance = calculateDistance(
						targetLatitude, targetLongitude,
						location.getLatitude(), location.getLongitude()
					);
					return distance <= radiusInKm;
				}
				return false;
			})
			.toList();
	}

	private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
		final int EARTH_RADIUS = 6371;

		double latDistance = Math.toRadians(lat2 - lat1);
		double lonDistance = Math.toRadians(lon2 - lon1);

		double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
			+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
			* Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		return EARTH_RADIUS * c;
	}

	public List<Event> getEventsByOwner(String username) {
		return eventRepository.findByOwner(username);
	}

	public void deleteEventById(Product.ProductIdentifier id) {
		eventRepository.deleteById(id);
	}

	public Page<Event> getOngoingAndUpcomingEvents(Pageable pageable) {
		LocalDateTime now = LocalDateTime.now();
		return eventRepository.findByStartDateBeforeAndEndDateAfterOrStartDateAfter(now, now, now, pageable);
	}

	public Page<Event> searchAndFilterEvents(String query, LocalDate date, String sort, Event.EventType eventType, Pageable pageable) {
		if (sort != null && !sort.isBlank()) {
			pageable = adjustSorting(pageable, sort);
		}

		Page<Event> filteredEvents = filterEvents(query, date, eventType, pageable);

		LocalDateTime now = LocalDateTime.now();

		return new PageImpl<>(
			filteredEvents.getContent().stream()
				.filter(event -> event.getEndDate().isAfter(now))
				.toList(),
			pageable,
			filteredEvents.getTotalElements()
		);
	}

	private Page<Event> filterEvents(String query, LocalDate date, Event.EventType eventType, Pageable pageable) {
		LocalDateTime startOfDay = date != null ? date.atStartOfDay() : null;
		LocalDateTime endOfDay = date != null ? date.atTime(LocalTime.MAX) : null;

		if (query != null && !query.isBlank() && date != null && eventType != null) {
			return eventRepository.findByNameContainingIgnoreCaseAndDateRangeAndType(query, startOfDay, endOfDay, eventType, pageable);
		}

		if (query != null && !query.isBlank() && eventType != null) {
			return eventRepository.findByNameContainingIgnoreCaseAndType(query, eventType, pageable);
		}

		if (date != null && eventType != null) {
			return eventRepository.findByDateRangeAndType(startOfDay, endOfDay, eventType, pageable);
		}

		if (query != null && !query.isBlank()) {
			return eventRepository.findByNameContainingIgnoreCase(query, pageable);
		}

		if (date != null) {
			return eventRepository.findByDateRange(startOfDay, endOfDay, pageable);
		}

		if (eventType != null) {
			return eventRepository.findByType(eventType, pageable);
		}

		return getOngoingAndUpcomingEvents(pageable);
	}

	private Pageable adjustSorting(Pageable pageable, String sort) {
		if ("low".equalsIgnoreCase(sort)) {
			return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.ASC, "price"));
		} else if ("high".equalsIgnoreCase(sort)) {
			return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "price"));
		}
		return pageable;
	}

	public List<Event> getNearbyEvents(String address, double radiusInKm) {
		Location targetLocation = prepareLocation(address);

		double targetLatitude = targetLocation.getLatitude();
		double targetLongitude = targetLocation.getLongitude();

		return eventRepository.findAll().stream()
			.filter(event -> {
				Location location = event.getLocation();
				if (location != null && location.getLatitude() != null && location.getLongitude() != null) {
					double distance = calculateDistance(
						targetLatitude, targetLongitude,
						location.getLatitude(), location.getLongitude()
					);
					return distance <= radiusInKm;
				}
				return false;
			})
			.toList();
	}
}
