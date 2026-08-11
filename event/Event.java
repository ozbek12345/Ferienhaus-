package de.elbtalgenuss.event;

import de.elbtalgenuss.hotel.Hotel;
import de.elbtalgenuss.location.Location;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import org.salespointframework.catalog.Product;
import org.javamoney.moneta.Money;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Represents an abstract event. BigEvent and SmallEvent inherit from this class.
 * An event has various attributes like name, description, type, and associated location.
 * This class extends the {@link Product} class provided by Salespoint.
 */
@Entity
public class Event extends Product {

	/**
	 * Enumeration representing the type of event.
	 */
	public enum EventType {
		BIG,
		SMALL
	}

	@Lob
	@Size(max = 1000, message = "Description cannot exceed 1000 characters")
	private String description;

	private String thumbnail;

	@DateTimeFormat(pattern = "yyyy-MM-dd'T'hh:mm")
	private LocalDateTime startDate;

	@DateTimeFormat(pattern = "yyyy-MM-dd'T'hh:mm")
	private LocalDateTime endDate;

	@ManyToOne
	private Location location;

	private String owner;

	@Enumerated(EnumType.STRING)
	private EventType eventType;

	@ManyToMany(mappedBy = "events")
	private List<Hotel> hotels;

	protected Event() {
		super("defaultName", Money.of(0, "EUR"));
	}

	/**
	 * Constructs a new {@code Event} using the encapsulated {@code EventDetails}.
	 *
	 * @param name     the name of the event
	 * @param price    the price of the event
	 * @param details  the encapsulated event details
	 */
	protected Event(String name, Money price, EventDetails details) {
		super(name, price);
		this.description = details.getDescription();
		this.thumbnail = details.getThumbnail();
		this.startDate = details.getStartDate();
		this.endDate = details.getEndDate();
		this.location = details.getLocation();
		this.eventType = details.getEventType();
		this.owner = details.getOwner();
	}

	public Event(String name) {
		super(name, Money.of(0, "EUR"));
		this.description = "";
		this.thumbnail = "";
		this.startDate = null;
		this.endDate = null;
		this.location = null;
		this.eventType = null;
		this.owner = "";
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

	public LocalDateTime getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDateTime startDate) {
		this.startDate = startDate;
	}

	public LocalDateTime getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDateTime endDate) {
		this.endDate = endDate;
	}

	public Location getLocation() {
		return location;
	}

	public void setLocation(Location location) {
		this.location = location;
	}

	public EventType getEventType() {
		return eventType;
	}

	public void setEventType(EventType eventType) {
		this.eventType = eventType;
	}

	public String getOwner() {
		return owner;
	}

	public void setOwner(String owner) {
		this.owner = owner;
	}

	public List<Hotel> getHotels() {
		return hotels;
	}

	public void setHotels(List<Hotel> hotels) {
		this.hotels = hotels;
	}

	@PreRemove
	private void removeEventsFromHotels() {
		for (Hotel hotel : hotels) {
			hotel.getEvents().remove(this);
		}
	}

	/**
	 * Inner class to encapsulate event details.
	 */
	public static class EventDetails {
		private final String description;
		private final String thumbnail;
		private final LocalDateTime startDate;
		private final LocalDateTime endDate;
		private final Location location;
		private final EventType eventType;
		private final String owner;

		public EventDetails(String description, String thumbnail, LocalDateTime startDate,
							LocalDateTime endDate, Location location, EventType eventType, String owner) {
			this.description = description;
			this.thumbnail = thumbnail;
			this.startDate = startDate;
			this.endDate = endDate;
			this.location = location;
			this.eventType = eventType;
			this.owner = owner;
		}

		public String getDescription() {
			return description;
		}

		public String getThumbnail() {
			return thumbnail;
		}

		public LocalDateTime getStartDate() {
			return startDate;
		}

		public LocalDateTime getEndDate() {
			return endDate;
		}

		public Location getLocation() {
			return location;
		}

		public EventType getEventType() {
			return eventType;
		}

		public String getOwner() {
			return owner;
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof Event)) return false;
		if (!super.equals(o)) return false;
		Event event = (Event) o;
		return Objects.equals(description, event.description) &&
			Objects.equals(thumbnail, event.thumbnail) &&
			Objects.equals(startDate, event.startDate) &&
			Objects.equals(endDate, event.endDate) &&
			Objects.equals(location, event.location) &&
			Objects.equals(owner, event.owner) &&
			eventType == event.eventType;
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), description, thumbnail, startDate, endDate, location, owner, eventType);
	}
}