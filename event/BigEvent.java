package de.elbtalgenuss.event;

import de.elbtalgenuss.location.Location;
import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import java.time.LocalDateTime;

/**
 * Represents a "BIG" event in the vacation home rental system.
 * Big events are typically booked once, require a location, and have a specified price and capacity.
 * This class extends the {@link Event} class with additional attributes specific to big events.
 */
@Entity
public class BigEvent extends Event {

	private int capacity;

	protected BigEvent() {
		super();
	}

	/**
	 * Constructs a new {@code BigEvent} with the specified attributes.
	 *
	 * @param name        the name of the event
	 * @param description the description of the event
	 * @param thumbnail   the thumbnail URL or path
	 * @param startDate   the start date and time of the event
	 * @param endDate     the end date and time of the event
	 * @param location    the location of the event
	 * @param capacity    the maximum capacity of the event
	 * @param price       the price of the event
	 * @param owner       the owner of the event
	 */
	public BigEvent(String name, String description, String thumbnail, LocalDateTime startDate, LocalDateTime endDate, Location location, int capacity, Money price, String owner) {
		super(name, price, new EventDetails(description, thumbnail, startDate, endDate, location, EventType.BIG, owner));
		this.capacity = capacity;
	}

	public int getCapacity() {
		return capacity;
	}

	void setCapacity(int capacity) {
		this.capacity = capacity;
	}
}
