package de.elbtalgenuss.hotel;

import de.elbtalgenuss.event.BigEvent;
import de.elbtalgenuss.event.Event;
import org.salespointframework.catalog.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller class for managing hotels.
 * Provides endpoints for CRUD operations, filtering, and hotel-specific functionality.
 */
@Controller
public class HotelController {

	private static final Logger LOG = LoggerFactory.getLogger(HotelController.class);

	private static final String ATTRIBUTE_HOTEL = "hotel";
	private static final String REDIRECT_LANDLORD = "redirect:/landlord";

	private final HotelService hotelService;

	/**
	 * Constructor for dependency injection of {@link HotelService}.
	 *
	 * @param hotelService the hotel service
	 */
	@Autowired
	public HotelController(HotelService hotelService) {
		this.hotelService = hotelService;
	}

	/**
	 * Retrieves the list of all hotels and adds them to the model.
	 *
	 * @param model the model to hold attributes
	 * @return the view name for the hotels page
	 */
	@GetMapping("/hotels")
	public String getHotelListings(Model model) {
		Streamable<Hotel> hotels = hotelService.getAllHotels();
		model.addAttribute("hotels", hotels);
		return "hotels";
	}

	/**
	 * Displays the form to add a new hotel.
	 *
	 * @param model the model to hold attributes
	 * @return the view name for the save hotel page
	 */
	@GetMapping("/hotels/add")
	public String showAddHotelForm(Model model) {
		model.addAttribute(ATTRIBUTE_HOTEL, new Hotel());
		return "save_hotel";
	}

	/**
	 * Saves a new or updated hotel.
	 * Requires the user to have the role of LANDLORD.
	 *
	 * @param hotelForm the form containing hotel data
	 * @return the redirect URL after saving
	 */
	@PostMapping("/hotels/save")
	@PreAuthorize("hasRole('LANDLORD')")
	public String saveHotel(@ModelAttribute HotelForm hotelForm) {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			hotelForm.setOwner(auth.getName());
			hotelService.saveOrUpdateHotel(hotelForm);
		} catch (IllegalArgumentException | IOException e) {
			LOG.error(e.getMessage());
			return "redirect:/hotel/create?error=InvalidAddress";
		}

		return "redirect:/hotels";
	}

	/**
	 * Displays the form to create a new hotel.
	 * Requires the user to have the role of LANDLORD.
	 *
	 * @param model the model to hold attributes
	 * @return the view name for the save hotel page
	 */
	@GetMapping("/hotels/create")
	@PreAuthorize("hasRole('LANDLORD')")
	public String createHotelForm(Model model) {
		model.addAttribute("hotelForm", new HotelForm());
		return "save_hotel";
	}

	/**
	 * Displays the form to edit an existing hotel.
	 * Checks if the authenticated user owns the hotel before allowing access.
	 *
	 * @param id the ID of the hotel to edit
	 * @param model the model to hold attributes
	 * @return the view name for the save hotel page
	 */
	@GetMapping("/hotels/edit/{id}")
	@PreAuthorize("hasRole('LANDLORD')")
	public String showEditHotelForm(@PathVariable Product.ProductIdentifier id, Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		Hotel hotel = hotelService.getHotelById(id).orElseThrow(() -> new IllegalArgumentException("Hotel not found"));

		if (!hotel.getOwner().equals(auth.getName())) {
			throw new AccessDeniedException("You do not have permission to edit this hotel");
		}

		HotelForm form = hotelService.convertToHotelForm(hotel);
		model.addAttribute("hotelForm", form);

		List<Event> eventsWithinRadius = hotelService.getBigEventsWithinRadiusForHotel(hotel, 2.0);
		model.addAttribute("eventsWithinRadius", eventsWithinRadius);

		return "save_hotel";
	}

	/**
	 * Retrieves and displays details of a specific hotel.
	 *
	 * @param id the ID of the hotel
	 * @param model the model to hold attributes
	 * @return the view name for the hotel details page
	 */
	@GetMapping("/hotels/{id}")
	public String getHotelDetails(@PathVariable Product.ProductIdentifier id, Model model) {
		Hotel hotel = hotelService.getHotelById(id).orElseThrow(() -> new IllegalArgumentException("Hotel not found"));

		if (hotel.getLocation() == null) {
			throw new IllegalArgumentException("Hotel location is missing");
		}

		model.addAttribute(ATTRIBUTE_HOTEL, hotel);
		model.addAttribute("location", hotel.getLocation());
		return "hotel";
	}

	/**
	 * Filters hotels based on various criteria and displays the results.
	 *
	 * @param name the name of the hotel
	 * @param minPrice the minimum price
	 * @param maxPrice the maximum price
	 * @param roomTypes the list of room types
	 * @param facilities the list of facilities
	 * @param location the location
	 * @param model the model to hold attributes
	 * @return the view name for the filtered hotels page
	 */
	@GetMapping("/hotels/filter")
	public String filterHotels(@RequestParam(required = false) String name,
							   @RequestParam(required = false) Integer minPrice,
							   @RequestParam(required = false) Integer maxPrice,
							   @RequestParam(required = false) List<String> roomTypes,
							   @RequestParam(required = false) List<String> facilities,
							   @RequestParam(required = false) String location,
							   Model model) {
		List<Hotel> filteredHotels = hotelService.filterHotels(name, minPrice, maxPrice, roomTypes, facilities, location);
		model.addAttribute("hotels", filteredHotels);
		return "hotels";
	}

	/**
	 * Retrieves hotels owned by the authenticated user.
	 * Requires the user to have the role of LANDLORD.
	 *
	 * @param model the model to hold attributes
	 * @return the view name for the user's hotels page
	 */
	@GetMapping("/my-hotels")
	@PreAuthorize("hasRole('LANDLORD')")
	public String myHotels(Model model) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String username = auth.getName();
		List<Hotel> hotels = hotelService.getHotelsByOwner(username);
		model.addAttribute("hotels", hotels);
		return "my-hotels";
	}

	/**
	 * Deletes a specific hotel by its ID.
	 *
	 * @param id the ID of the hotel to delete
	 * @return a ResponseEntity with a redirect header
	 */
	@PostMapping("/hotels/delete/{id}")
	public ResponseEntity<Void> deleteHotel(@PathVariable("id") String id) {
		hotelService.deleteHotelById(id);
		return ResponseEntity.ok().header("Refresh", "0; URL=/my-hotels").build();
	}
}
