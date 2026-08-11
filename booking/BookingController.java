package de.elbtalgenuss.booking;

import de.elbtalgenuss.event.Event;
import de.elbtalgenuss.giftcard.GiftcardService;
import de.elbtalgenuss.hotel.HotelService;
import jakarta.validation.Valid;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.core.Currencies;
import org.salespointframework.order.Order;
import org.salespointframework.payment.Cash;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Booking Front-End Controller.
 */
@Controller
@PreAuthorize("isAuthenticated()")
@RequestMapping("/booking")
public class BookingController {
	private static final Logger LOG = LoggerFactory.getLogger(BookingController.class);
	private static final String INDEX_REDIRECT = "redirect:/";

	@Autowired
	private BookingService bookingService;
	@Autowired
	private HotelService hotelService;
	@Autowired
	private GiftcardService giftcardService;
	@Autowired
	private BookingValidator bookingValidator;

	@GetMapping
	public String index(Model model, @LoggedIn Optional<UserAccount> user) {
		if (user.isEmpty()) {
			return INDEX_REDIRECT;
		}

		boolean isLandlord = user.get().getRoles().toList().contains(Role.of("LANDLORD"));
		model.addAttribute("isLandlord", isLandlord);
        List<Booking> bookings;
        if (isLandlord) {
			// We want all bookings for the hotels owned by the landlord.
            bookings = this.hotelService.getHotelsByOwner(user.get().getUsername()).stream()
                    .map(this.bookingService::getBookings)
                    .flatMap(List::stream)
					.filter(booking -> !booking.isCanceled())
                    .toList();
        } else {
            bookings = this.bookingService.getBookingsByUser(user.get())
				.stream()
				.filter(booking -> !booking.isCanceled())
				.toList();
        }

        model.addAttribute("bookings", bookings);
        return "booking-overview";
	}

	@PostMapping("/pay/{id}")
	public String payBooking(@PathVariable String id, @LoggedIn Optional<UserAccount> user) {
		if (user.isPresent()) {
			var booking = this.bookingService.getBooking(Order.OrderIdentifier.of(id));
			if (booking.isPresent()) {
				this.bookingService.payBooking(booking.get(), true);
				this.bookingService.payBooking(booking.get(), false);
			}
		}

		return "redirect:/booking";
	}

	@PostMapping("/cancel/{id}")
	public String cancelBooking(@PathVariable String id, @LoggedIn Optional<UserAccount> user) {
		if (user.isPresent()) {
			var booking = this.bookingService.getBooking(Order.OrderIdentifier.of(id));
            booking.ifPresent(value -> this.bookingService.cancelBooking(value, "Canceled by tenant."));
		}

		return "redirect:/booking";
	}

	@PostMapping("/confirm/{id}")
	public String confirmBooking(@PathVariable String id, @LoggedIn Optional<UserAccount> user) {
		if (user.isPresent()) {
			var booking = this.bookingService.getBooking(Order.OrderIdentifier.of(id));
			booking.ifPresent(value -> this.bookingService.confirmBooking(value));
		}

		return "redirect:/booking";
	}

	@GetMapping("/{name}")
	public String booking(Model model, @PathVariable String name) {
		var hotel = this.hotelService.getHotelById(Product.ProductIdentifier.of(name));
		if (hotel.isEmpty()) {
			// TODO: Display error screen.
			return INDEX_REDIRECT;
		}

		model.addAttribute("path", name);
		model.addAttribute("bookingForm", new BookingForm());

		// Read the data from the entity and display it.
		var hotelName = hotel.get().getName();
		model.addAttribute("title", hotelName + " - Buchung");

		model.addAttribute("hotel", hotel.get());
		model.addAttribute("events", hotel.get().getEvents().stream()
			.filter(event -> event.getEventType() == Event.EventType.BIG).toList());

		return "booking";
	}

	private boolean isWithinRange(LocalDate start, LocalDate end, LocalDate test) {
		return test.isAfter(start) && test.isBefore(end);
	}

	@PostMapping("/{name}")
	public String bookingSubmit(Model model, @PathVariable String name, @LoggedIn Optional<UserAccount> user,
								@ModelAttribute @Valid BookingForm bookingForm, BindingResult result) {
		var hotel = this.hotelService.getHotelById(Product.ProductIdentifier.of(name));
		if (hotel.isEmpty() || user.isEmpty()) {
			return INDEX_REDIRECT;
		}

		model.addAttribute("hotel", hotel.get());
		model.addAttribute("path", name);
		this.bookingValidator.validate(bookingForm, result);
		if (result.hasErrors()) {
			return "booking";
		}

		var startDate = LocalDate.ofInstant(bookingForm.getStart().toInstant(), ZoneId.systemDefault());
		var endDate = LocalDate.ofInstant(bookingForm.getEnd().toInstant(), ZoneId.systemDefault());

		// Check if the hotel is already booked.
		var bookings = this.bookingService.getBookings(hotel.get());
		if (bookings != null) {
			boolean alreadyBooked = bookings.stream().anyMatch(b -> isWithinRange(b.getStartDate(), b.getEndDate(), startDate)
                    || isWithinRange(b.getStartDate(), b.getEndDate(), endDate));
			if (alreadyBooked) {
				// TODO: Display this error message.
				result.reject("alreadyBooked", "Das Haus ist bereits in diesem Zeitraum gebucht!");
				return "booking";
			}
		}

		var events = bookingForm.getEvents();
		if (events == null) {
			events = List.of();
		}

		var price = hotel.get().getPrice().multiply(ChronoUnit.DAYS.between(startDate, endDate));
		for (var event : events) {
			price.add(event.getPrice().multiply(bookingForm.getGuests()));
		}

		var giftcard = this.giftcardService.getGiftcardByCode(bookingForm.getGiftcard());
		if (giftcard.isPresent() && !giftcard.get().isRedeemed()) {
			price = Money.of(
				this.giftcardService.redeemGiftcard(bookingForm.getGiftcard(), price.getNumber().doubleValueExact()),
				Currencies.EURO);
		}

		// Default to cash for now.
		var booking = new Booking(user.get().getId(), Cash.CASH, hotel.get(),
			startDate, endDate, price, events);
		this.bookingService.createBooking(booking);

		return INDEX_REDIRECT;
	}
}
