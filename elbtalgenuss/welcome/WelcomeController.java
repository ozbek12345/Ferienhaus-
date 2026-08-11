/*
 * Copyright 2014-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.elbtalgenuss.welcome;

import de.elbtalgenuss.event.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import de.elbtalgenuss.hotel.Hotel;
import de.elbtalgenuss.hotel.HotelService;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Stream;

@Controller
public class WelcomeController {

 	@Autowired
	private EventService eventService;
	private final HotelService hotelService;

	// Constructor to inject HotelService
	public WelcomeController(HotelService hotelService) {
		this.hotelService = hotelService;
	}

	@GetMapping("/")
	public String index(Model model) {
        	model.addAttribute("events", eventService.getAllEvents());

		// Add the list of hotels to the model so it can be accessed in the Thymeleaf template
		model.addAttribute("hotels", hotelService.getAllHotels()	);

		return "welcome";
	}
}
