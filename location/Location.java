package de.elbtalgenuss.location;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Location {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String streetName;
	private String houseNumber;
	private String zipCode;
	private Double latitude;
	private Double longitude;

	protected Location() {}

	/**
	 * Constructs a new {@code Location} with the specified street name,
	 * house number, and zip code.
	 *
	 * @param streetName  the name of the street
	 * @param houseNumber the house number
	 * @param zipCode     the postal code
	 */
	public Location(String streetName, String houseNumber, String zipCode) {
		this.streetName = streetName;
		this.houseNumber = houseNumber;
		this.zipCode = zipCode;
	}

	@Override
	public String toString() {
		return streetName + " " + houseNumber + ", " + zipCode;
	}

	// Getters and setters
	public Long getId() {
		return id;
	}

	public String getStreetName() {
		return streetName;
	}

	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}

	public String getHouseNumber() {
		return houseNumber;
	}

	public void setHouseNumber(String houseNumber) {
		this.houseNumber = houseNumber;
	}

	public String getZipCode() {
		return zipCode;
	}

	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}

	public Double getLatitude() {
		return latitude;
	}

	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}

	public String getAddress() {
		return streetName + " " + houseNumber + ", " + zipCode;
	}

}