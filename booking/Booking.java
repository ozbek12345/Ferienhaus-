package de.elbtalgenuss.booking;

import de.elbtalgenuss.event.Event;
import de.elbtalgenuss.hotel.Hotel;
import jakarta.persistence.*;

import org.salespointframework.order.Order;
import org.salespointframework.payment.PaymentMethod;
import org.salespointframework.useraccount.UserAccount;

import javax.money.MonetaryAmount;

import java.time.LocalDate;
import java.util.List;

/**
 * Database representation of a booking.
 */
@Entity
public class Booking extends Order {
	@ManyToOne
	private Hotel hotel;
	@ManyToMany
	private List<Event> events;

	private LocalDate startDate;
	private LocalDate endDate;

	/**
	 * Price of the booking including the apartment and any events.
	 */
	private MonetaryAmount price;

	/** Has the booking been confirmed by the apartment's landlord? */
	protected boolean confirmed = false;
	/** Was the down payment paid? */
	protected boolean downPayment = false;

	public Booking() {}

	public Booking(UserAccount.UserAccountIdentifier identifier, PaymentMethod paymentMethod,
				   Hotel hotel, LocalDate start, LocalDate end, MonetaryAmount price, List<Event> events) {
		super(identifier, paymentMethod);
		this.hotel = hotel;
		this.startDate = start;
		this.endDate = end;

		this.price = price;
		this.events = events;
	}

	public Hotel getHotel() {
		return hotel;
	}

	public List<Event> getEvents() {
		return events;
	}

	public MonetaryAmount getPrice() {
		return this.price;
	}

	public boolean isConfirmed() {
		return this.confirmed;
	}

	public LocalDate getStartDate() {
		return this.startDate;
	}

	public LocalDate getEndDate() {
		return this.endDate;
	}

	@Override
	public String toString() {
		return "Booking{" +
			"hotel=" + hotel +
			", events=" + events +
			", startDate=" + startDate +
			", endDate=" + endDate +
			", price=" + price +
			'}';
	}
}
