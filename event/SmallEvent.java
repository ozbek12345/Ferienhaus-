package de.elbtalgenuss.event;

import de.elbtalgenuss.location.Location;
import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.springframework.lang.NonNull;

import java.time.LocalDateTime;

@Entity
public class SmallEvent extends Event {

	private boolean isRecurring;

	protected SmallEvent() {
		super();
	}

	/**
	 * Constructs a new {@code SmallEvent} with the specified attributes.
	 *
	 * @param name        the name of the event
	 * @param description the description of the event
	 * @param thumbnail   the thumbnail URL or path
	 * @param startDate   the start date and time of the event
	 * @param endDate     the end date and time of the event
	 * @param location    the location of the event
	 * @param isRecurring whether the event is recurring
	 * @param owner       the owner of the event
	 */
	public SmallEvent(String name, String description, String thumbnail, LocalDateTime startDate, LocalDateTime endDate, Location location, boolean isRecurring, String owner) {
		super(name, Money.of(0, "EUR"), new EventDetails(description, thumbnail, startDate, endDate, location, EventType.SMALL, owner));
		this.isRecurring = isRecurring;
	}

	@Override
	@NonNull
	public Money getPrice() {
		return Money.of(0, "EUR");
	}

	public boolean isRecurring() {
		return isRecurring;
	}

	public void setRecurring(boolean recurring) {
		this.isRecurring = recurring;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		SmallEvent that = (SmallEvent) obj;
		return isRecurring == that.isRecurring && super.equals(obj);
	}

	@Override
	public int hashCode() {
		return super.hashCode() + Boolean.hashCode(isRecurring);
	}
}
