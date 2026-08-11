package de.elbtalgenuss.hotel;

import org.salespointframework.catalog.Product;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;



/**
 * Represents a form object for creating or updating a {@link Hotel}.
 * Used to transfer data between the view and the controller.
 */
public class HotelForm {

	/**
	 * The unique identifier of the hotel, used for updates.
	 */
	private Product.ProductIdentifier id;

	/**
	 * The name of the hotel.
	 */
	private String name;

	/**
	 * A description of the hotel.
	 */
	private String description;

	/**
	 * The URL or path to the thumbnail image of the hotel.
	 */
	private String thumbnail;

	/**
	 * A list of room types offered by the hotel.
	 */
	private List<String> roomTypes;

	/**
	 * A list of facilities available at the hotel.
	 */
	private List<String> facilities;

	/**
	 * The username of the owner of the hotel.
	 */
	private String owner;

	/**
	 * A list of event identifiers associated with the hotel.
	 */
	private List<Product.ProductIdentifier> events;

	/**
	 * The location of the hotel, typically in string format (e.g., address or city).
	 */
	private String location;

	/**
	 * The price per night for the hotel.
	 * Must be a positive value.
	 */
	@NotNull
	@Min(0)
	private double price = 1.00;

	/**
	 * The uploaded file for the hotel thumbnail image.
	 */	private MultipartFile thumbnailFile;

	// Getters and Setters

	public List<Product.ProductIdentifier> getEvents() {
		return events;
	}

	public void setEvents(List<Product.ProductIdentifier> events) {
		this.events = events;
	}

	public List<String> getRoomTypes() { return roomTypes;}
	public void setRoomTypes(List<String> roomTypes) { this.roomTypes = roomTypes; }

	public List<String> getFacilities() { return facilities; }
	public void setFacilities(List<String> facilities) { this.facilities = facilities; }

	public MultipartFile getThumbnailFile() {
		return thumbnailFile;
	}

	public void setThumbnailFile(MultipartFile thumbnailFile) {
		this.thumbnailFile = thumbnailFile;
	}

	public Product.ProductIdentifier getId() {
		return id != null && id.toString().isEmpty() ? null : id;
	}

	public void setId(Product.ProductIdentifier id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getThumbnail() {
		return thumbnail;
	}
	public void setThumbnail(String photos) {this.thumbnail = photos; }

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}
	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}
}