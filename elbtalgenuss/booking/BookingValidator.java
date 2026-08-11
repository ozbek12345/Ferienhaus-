package de.elbtalgenuss.booking;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class BookingValidator implements Validator {
	@Override
	public boolean supports(Class<?> clazz) {
		return BookingForm.class.equals(clazz);
	}

	@Override
	public void validate(Object target, Errors errors) {
		BookingForm bookingForm = (BookingForm) target;

		var start = LocalDate.ofInstant(bookingForm.getStart().toInstant(), ZoneId.systemDefault());
		var end = LocalDate.ofInstant(bookingForm.getEnd().toInstant(), ZoneId.systemDefault());

		if (start.isAfter(end)) {
			errors.reject("end", "Ein negativer Zeitraum kann nicht gebucht werden!");
		}

		var now = LocalDate.now();
		if (start.isBefore(now) || end.isBefore(now)) {
			errors.reject("past", "Der Zeitraum liegt in der Vergangenheit");
		}
	}
}
