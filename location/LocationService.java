package de.elbtalgenuss.location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LocationService {

	private final LocationRepository locationRepository;
	private final OpenStreetMapService openStreetMapService;

	/**
	 * Constructs a {@code LocationService} with the specified dependencies.
	 *
	 * @param locationRepository    the repository for managing location entities
	 * @param openStreetMapService  the service for retrieving geographic coordinates
	 */
	@Autowired
	public LocationService(LocationRepository locationRepository, OpenStreetMapService openStreetMapService) {
		this.locationRepository = locationRepository;
		this.openStreetMapService = openStreetMapService;
	}


	/**
	 * Sets a location based on the provided address details.
	 * If the location already exists in the repository, it returns the existing location.
	 * Otherwise, it creates a new {@link Location} using geographic coordinates
	 * retrieved from the {@link OpenStreetMapService}.
	 *
	 * @param streetName  the name of the street
	 * @param houseNumber the house number (optional; can be null or empty)
	 * @param zipCode     the postal code
	 * @return the existing or newly created {@link Location}
	 */
	public Location setLocation(String streetName, String houseNumber, String zipCode) {
		Optional<Location> existingLocation;

		if (houseNumber == null || houseNumber.isEmpty()) {
			existingLocation = locationRepository.findByStreetNameAndZipCode(streetName, zipCode);
		} else {
			existingLocation = locationRepository.findByStreetNameAndHouseNumberAndZipCode(streetName, houseNumber, zipCode);
		}

		if (existingLocation.isPresent()) {
			return existingLocation.get();
		} else {
			double[] coordinates;
			try {
				coordinates = openStreetMapService.getCoordinates(streetName, houseNumber, zipCode);
			} catch (RuntimeException e) {
				throw new IllegalArgumentException("Unable to determine location coordinates: " + e.getMessage());
			}

			Location newLocation = new Location(streetName, houseNumber, zipCode);
			newLocation.setLatitude(coordinates[0]);
			newLocation.setLongitude(coordinates[1]);

			return locationRepository.save(newLocation);
		}
	}

	/**
	 * Retrieves a location by its unique ID.
	 *
	 * @param id the ID of the location
	 * @return an {@link Optional} containing the location if found, or empty if not
	 */
	public Optional<Location> getLocationById(Long id) {
		return locationRepository.findById(id);
	}
}