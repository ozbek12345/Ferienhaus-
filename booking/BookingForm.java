package de.elbtalgenuss.booking;

import de.elbtalgenuss.event.Event;

import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

public class BookingForm {
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date start;
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date end;
	private int guests = 1;
	private String giftcard = "";
	private List<Event> events;

	public BookingForm() {}

	public BookingForm(Date start, Date end, int guests) {
		this.start = start;
		this.end = end;
		this.guests = guests;
	}

	public Date getStart() {
		return start;
	}

	public void setStart(Date start) {
		this.start = start;
	}

	public Date getEnd() {
		return end;
	}

	public void setEnd(Date end) {
		this.end = end;
	}

	public int getGuests() {
		return guests;
	}

	public void setGuests(int guests) {
		this.guests = guests;
	}

	public String getGiftcard() {
		return giftcard;
	}

	public void setGiftcard(String giftcard) {
		this.giftcard = giftcard;
	}

	public List<Event> getEvents() {
		return events;
	}

	public void setEvents(List<Event> events) {
		this.events = events;
	}

	@Override
	public String toString() {
		return "BookingForm{" +
			"start=" + start +
			", end=" + end +
			", guests=" + guests +
			", events=" + events +
			'}';
	}
}
