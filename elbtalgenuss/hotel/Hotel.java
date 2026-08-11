package de.elbtalgenuss.hotel;

import de.elbtalgenuss.event.Event;
import de.elbtalgenuss.location.Location;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a hotel entity in the system.
 * Extends the {@link Product} class to include additional hotel-specific details such as location,
 * description, room types, facilities, and events.
 */
@Entity
public class Hotel extends Product {

	/**
	 * The owner of the hotel, identified by their username.
	 */
	private String owner;

	/**
	 * The location of the hotel.
	 */
	@ManyToOne
	private Location location;

	/**
	 * A detailed description of the hotel. Maximum length: 1000 characters.
	 */
	@Lob
	@Size(max = 1000, message = "description cannot exceed 1000 characters")
	private String description;

	/**
	 * The URL or path to the thumbnail image of the hotel.
	 */
	private String thumbnail;

	/**
	 * A list of room types offered by the hotel.
	 */
	@ElementCollection
	@CollectionTable(name = "hotel_room_types", joinColumns = @JoinColumn(name = "hotel_id"))
	private List<String> roomTypes = new ArrayList<>();

	/**
	 * A list of facilities available at the hotel.
	 */
	@ElementCollection
	@CollectionTable(name = "hotel_facilities", joinColumns = @JoinColumn(name = "hotel_id"))
	private List<String> facilities = new ArrayList<>();

	/**
	 * A list of events associated with the hotel.
	 */
	@ManyToMany
	@JoinTable(
		name = "hotel_events",
		joinColumns = @JoinColumn(name = "hotel_id"),
		inverseJoinColumns = @JoinColumn(name = "event_id")
	)
	private List<Event> events = new ArrayList<>();

	// Constructors
	public Hotel() {
	}

	public Hotel(String name, Location location, Money price, String description, String thumbnail,
				 List<String> roomTypes, List<String> facilities, String owner) {
		super(name, price);
		this.location = location;
		this.description = description;
		this.thumbnail = thumbnail;
		this.roomTypes = roomTypes;
		this.facilities = facilities;
		this.owner = owner;
	}

	// Getters and Setters

	public Location getLocation() {
		return location;
	}

	public void setLocation(Location location) {
		this.location = location;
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

	public void setThumbnail(String thumbnail) {
		this.thumbnail = thumbnail;
	}

	public List<String> getRoomTypes() {
		return roomTypes;
	}

	public void setRoomTypes(List<String> roomTypes) {
		this.roomTypes = roomTypes;
	}

	public List<String> getFacilities() {
		return facilities;
	}

	public void setFacilities(List<String> facilities) {
		this.facilities = facilities;
	}

	public String getOwner() {return owner;}

	public void setOwner(String owner) {
		this.owner = owner;
	}

	public List<Event> getEvents() {
		return events;
	}

	public void setEvents(List<Event> events) {
		this.events = events;
	}

	public void addEvent(Event event) {
		this.events.add(event);
	}

	public void removeEvent(Event event) {
		this.events.remove(event);
	}

}
