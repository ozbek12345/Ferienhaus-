package de.elbtalgenuss.booking;

import de.elbtalgenuss.hotel.Hotel;

import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class BookingService {
	/** Down payment factor of 10%. */
	private static final float DOWN_PAYMENT_FACTOR = 0.1f;

	@Autowired
	private OrderManagement<Booking> repository;

	protected void saveBooking(Booking booking) {
		this.repository.save(booking);
	}

	protected Optional<Booking> getBooking(Order.OrderIdentifier id) {
		return this.repository.get(id);
	}

	/**
	 * Setup parameters for the given booking and save it into the database.
	 */
	public void createBooking(Booking booking) {
		Assert.notNull(booking.getPaymentMethod(), "Payment method cannot be null!");
		var totalPrice = booking.getPrice();

		booking.addChargeLine(totalPrice.multiply(DOWN_PAYMENT_FACTOR), "Down payment");
		booking.addChargeLine(totalPrice.multiply(1 - DOWN_PAYMENT_FACTOR), "Remaining payment");
		saveBooking(booking);
	}

	public List<Booking> getBookings(Hotel hotel) {
		return this.repository.findAll(Pageable.unpaged())
			.filter(booking -> Objects.equals(booking.getHotel().getId(), hotel.getId()))
			.toList();
	}

	public List<Booking> getBookingsByUser(UserAccount userAccount) {
		return this.repository.findAll(Pageable.unpaged())
			.filter(booking -> Objects.equals(booking.getUserAccountIdentifier(), userAccount.getId()))
			.toList();
	}

	/**
	 * Pay the booking. Specify whether the down payment or the remaining payment should be paid
	 * with the {@code downPayment} parameter.
	 *
	 * @param booking the booking to be paid
	 * @param downPayment whether the down payment should be paid
	 */
	public void payBooking(Booking booking, boolean downPayment) {
		if (downPayment) {
			booking.downPayment = true;
			saveBooking(booking);
		} else if (booking.downPayment) {
			// Pay the remaining amount if the down payment is already paid.
			this.repository.payOrder(booking);
		}
	}

	/**
	 * Cancel a booking and delete it from the database.
	 */
	public void cancelBooking(Booking booking, String reason) {
		this.repository.cancelOrder(booking, reason);

		// If the booking was canceled by the owner, notify the customer.
		// If the customer canceled it, notify the owner.
	}

	/**
	 * Confirm the given booking.
	 */
	public void confirmBooking(Booking booking) {
		booking.confirmed = true;
		saveBooking(booking);
	}
}
