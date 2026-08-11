package de.elbtalgenuss.hotel;

import de.elbtalgenuss.event.*;
import de.elbtalgenuss.fileupload.FileUploadService;
import de.elbtalgenuss.location.Location;
import de.elbtalgenuss.location.LocationService;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service class for managing hotels.
 * Provides methods for CRUD operations, filtering, and additional functionalities like associating events
 * and handling file uploads.
 */
@Service
public class HotelService {

	private static final Logger LOG = LoggerFactory.getLogger(HotelService.class);

	private final HotelRepository hotelRepository;
	private final LocationService locationService;
	private final FileUploadService fileUploadService;
	private final EventService eventService;

	/**
	 * Constructor for dependency injection.
	 *
	 * @param hotelRepository   Repository for hotel entities.
	 * @param locationService   Service for managing locations.
	 * @param fileUploadService Service for handling file uploads.
	 * @param eventService      Service for managing events.
	 */
	@Autowired
	public HotelService(HotelRepository hotelRepository, LocationService locationService, FileUploadService fileUploadService, EventService eventService) {
		this.hotelRepository = hotelRepository;
		this.locationService = locationService;
		this.fileUploadService = fileUploadService;
		this.eventService = eventService;
	}

	/**
	 * Retrieves all hotels from the repository.
	 *
	 * @return Streamable collection of hotels.
	 */
	public Streamable<Hotel> getAllHotels() {
		return hotelRepository.findAll();
	}

	/**
	 * Finds a hotel by its identifier.
	 *
	 * @param id The identifier of the hotel.
	 * @return An Optional containing the hotel if found, or empty otherwise.
	 */
	public Optional<Hotel> getHotelById(Product.ProductIdentifier id) {
		return hotelRepository.findById(id);
	}

	/**
	 * Creates a new hotel instance.
	 *
	 * @param name        The name of the hotel.
	 * @param address     The address of the hotel.
	 * @param price       The price per night.
	 * @param description A description of the hotel.
	 * @param thumbnail   The URL or path to the thumbnail image.
	 * @param roomTypes   A list of room types available at the hotel.
	 * @param facilities  A list of facilities available at the hotel.
	 * @param owner       The owner of the hotel.
	 * @return The created hotel instance.
	 * @throws IllegalArgumentException if the price is zero or negative.
	 */
	public Hotel createHotel(String name, String address, Money price, String description, String thumbnail, List<String> roomTypes, List<String> facilities, String owner) {
		if (price.isLessThanOrEqualTo(Money.of(0, price.getCurrency()))) {
			throw new IllegalArgumentException("Price must be greater than zero");
		}
		try {
			Location location = prepareLocation(address);
			return new Hotel(name, location, price, description, thumbnail, roomTypes, facilities, owner);
		} catch (IllegalArgumentException e) {
			LOG.error(e.getMessage());
		}
		return null;
	}

	/**
	 * Prepares a location based on a given address string.
	 *
	 * @param address The address in the format "Street 32, 01159".
	 * @return A Location object.
	 * @throws IllegalArgumentException if the address format is invalid.
	 */
	public Location prepareLocation(String address) throws IllegalArgumentException {
		String regex = "^(.*)\\s(\\d+),\\s(\\d{5})$";
		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(address);

		if (matcher.matches()) {
			String street = matcher.group(1).trim();
			String streetNumber = matcher.group(2) != null ? matcher.group(2).trim() : null;
			String zipCode = matcher.group(3).trim();
			return locationService.setLocation(street, streetNumber, zipCode);
		} else {
			throw new IllegalArgumentException("Invalid address format. Expected format: 'Street 32, 01159'");
		}
	}

	/**
	 * Saves a hotel to the repository.
	 *
	 * @param hotel The hotel to save.
	 * @return The saved hotel instance.
	 */
	public Hotel saveHotel(Hotel hotel) {
		return hotelRepository.save(hotel);
	}

	/**
	 * Converts a Hotel entity into a HotelForm.
	 *
	 * @param hotel The hotel to convert.
	 * @return The corresponding HotelForm object.
	 */
	public HotelForm convertToHotelForm(Hotel hotel) {
		HotelForm form = new HotelForm();
		form.setId(hotel.getId());
		form.setName(hotel.getName());
		form.setDescription(hotel.getDescription());
		form.setThumbnail(hotel.getThumbnail());
		form.setFacilities(hotel.getFacilities());
		form.setRoomTypes(hotel.getRoomTypes());
		form.setOwner(hotel.getOwner());
		Money price = Money.from(hotel.getPrice());
		form.setPrice(price.getNumber().doubleValueExact());

		Location location = hotel.getLocation();
		if (location != null) {
			String address = String.format("%s %s, %s",
				location.getStreetName(),
				location.getHouseNumber(),
				location.getZipCode());
			form.setLocation(address);
		}

		List<Product.ProductIdentifier> eventIds = hotel.getEvents().stream()
			.map(Event::getId)
			.toList();
		form.setEvents(eventIds);

		return form;
	}

	/**
	 * Saves or updates a hotel based on a HotelForm.
	 *
	 * @param hotelForm The HotelForm containing hotel details.
	 * @throws IOException if an error occurs during file upload.
	 */
	public void saveOrUpdateHotel(HotelForm hotelForm) throws IOException {
		Location location = prepareLocation(hotelForm.getLocation());

		MultipartFile thumbnailFile = hotelForm.getThumbnailFile();
		if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
			Long imageId = fileUploadService.uploadFile(thumbnailFile, hotelForm.getOwner());
			String filePath = fileUploadService.getFilePath(imageId);
			hotelForm.setThumbnail(filePath);
		}

		Hotel hotel;

		if (hotelForm.getId() != null) {
			hotel = getHotelById(hotelForm.getId())
				.orElseThrow(() -> new IllegalArgumentException("Hotel not found with ID: " + hotelForm.getId()));

			if (!hotel.getOwner().equals(hotelForm.getOwner())) {
				throw new IllegalArgumentException("Cannot change the owner of the hotel.");
			}

			updateHotel(hotel, hotelForm);
		} else {
			hotel = createHotel(
				hotelForm.getName(),
				hotelForm.getLocation(),
				Money.of(hotelForm.getPrice(), "EUR"),
				hotelForm.getDescription(),
				hotelForm.getThumbnail(),
				hotelForm.getRoomTypes(),
				hotelForm.getFacilities(),
				hotelForm.getOwner()
			);
		}

		List<Event> selectedEvents = Optional.ofNullable(hotelForm.getEvents())
			.orElse(Collections.emptyList())
			.stream()
			.map(eventService::getEventById)
			.filter(Optional::isPresent)
			.map(Optional::get)
			.toList();

		hotel.getEvents().clear();
		hotel.getEvents().addAll(selectedEvents);

		saveHotel(hotel);
	}

	/**
	 * Retrieves all events associated with a specific hotel.
	 *
	 * @param hotelId The identifier of the hotel.
	 * @return A list of events associated with the hotel.
	 */
	public List<Event> getEventsForHotel(Product.ProductIdentifier hotelId) {
		Hotel hotel = getHotelById(hotelId)
			.orElseThrow(() -> new IllegalArgumentException("Hotel not found with ID: " + hotelId));
		return hotel.getEvents();
	}

	/**
	 * Updates an existing hotel with details from a HotelForm.
	 *
	 * @param existingHotel The existing hotel entity.
	 * @param hotelForm     The form containing updated details.
	 * @return The updated hotel instance.
	 */
	public Hotel updateHotel(Hotel existingHotel, HotelForm hotelForm) {
		if (existingHotel == null || hotelForm == null) {
			throw new IllegalArgumentException("Hotel and HotelForm must not be null");
		}

		existingHotel.setName(hotelForm.getName());
		existingHotel.setDescription(hotelForm.getDescription());
		existingHotel.setThumbnail(hotelForm.getThumbnail());
		existingHotel.setFacilities(hotelForm.getFacilities());
		existingHotel.setRoomTypes(hotelForm.getRoomTypes());
		existingHotel.setOwner(hotelForm.getOwner());
		existingHotel.setPrice(existingHotel.getPrice());

		if (hotelForm.getLocation() != null) {
			try {
				Location updatedLocation = prepareLocation(hotelForm.getLocation());
				existingHotel.setLocation(updatedLocation);
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("Invalid address format: " + hotelForm.getLocation(), e);
			}
		}

		return saveHotel(existingHotel);
	}

	/**
	 * Filters hotels based on various criteria.
	 *
	 * @param name       The name of the hotel.
	 * @param minPrice   The minimum price.
	 * @param maxPrice   The maximum price.
	 * @param roomTypes  A list of room types to filter by.
	 * @param facilities A list of facilities to filter by.
	 * @param location   The location to filter by.
	 * @return A list of hotels matching the given criteria.
	 */
	public List<Hotel> filterHotels(String name, Integer minPrice, Integer maxPrice, List<String> roomTypes, List<String> facilities, String location) {
		return hotelRepository.findAll().stream()
			.filter(hotel -> (name == null || hotel.getName().contains(name)) &&
				(minPrice == null || hotel.getPrice().getNumber().intValue() >= minPrice) &&
				(maxPrice == null || hotel.getPrice().getNumber().intValue() <= maxPrice) &&
				(roomTypes == null || roomTypes.isEmpty() || roomTypes.stream().anyMatch(hotel.getRoomTypes()::contains)) &&
				(facilities == null || facilities.isEmpty() || facilities.stream().anyMatch(hotel.getFacilities()::contains)) &&
				(location == null || hotel.getLocation().getAddress().contains(location)))
			.collect(Collectors.toList());
	}

	/**
	 * Retrieves big events within a specific radius for a given hotel.
	 *
	 * @param hotel       The hotel for which to find events.
	 * @param radiusInKm  The radius in kilometers.
	 * @return A list of big events within the radius.
	 * @throws IllegalArgumentException if the hotel's location is not set.
	 */
	public List<Event> getBigEventsWithinRadiusForHotel(Hotel hotel, double radiusInKm) {
		if (hotel.getLocation() == null) {
			throw new IllegalArgumentException("Hotel location is not set");
		}

		String address = String.format("%s %s, %s",
			hotel.getLocation().getStreetName(),
			hotel.getLocation().getHouseNumber(),
			hotel.getLocation().getZipCode()
		);

		return eventService.getEventsWithinRadius(address, radiusInKm).stream()
			.filter(event -> event.getEventType() == Event.EventType.BIG)
			.toList();
	}

	/**
	 * Retrieves hotels owned by a specific user.
	 *
	 * @param owner The username of the owner.
	 * @return A list of hotels owned by the user.
	 */
	public List<Hotel> getHotelsByOwner(String owner) {
		return hotelRepository.findAllByOwner(owner);
	}

	/**
	 * Deletes a hotel by its identifier.
	 *
	 * @param id The identifier of the hotel to delete.
	 */
	public void deleteHotelById(String id) {
		hotelRepository.deleteById(Product.ProductIdentifier.of(id));
	}
}
