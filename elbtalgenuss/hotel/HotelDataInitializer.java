package de.elbtalgenuss.hotel;

import jakarta.annotation.PostConstruct;
import org.javamoney.moneta.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HotelDataInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(HotelDataInitializer.class);

    // Constants
    private static final String DEFAULT_CREATOR = "David";
    private static final String ROOM_TYPE_PENTHOUSE = "Penthouse";
    private static final String ROOM_TYPE_DELUXE = "Deluxe";
    private static final String ROOM_TYPE_EINZELZIMMER = "Einzelzimmer";
    private static final String ROOM_TYPE_DOPPELZIMMER = "Doppelzimmer";
    private static final String ROOM_TYPE_FAMILIENZIMMER = "Familienzimmer";
    private static final String ROOM_TYPE_SUITE = "Suite";
    private static final String ROOM_TYPE_JUNIOR = "Junior Suite";
    private static final String ROOM_FACILITY_WIFI = "Wi-Fi";
    private static final String ROOM_FACILITY_RESTAURANT = "Restaurant";
    private static final String ROOM_FACILITY_SPA = "Spa";

    private final HotelService hotelService;

    @Autowired
    public HotelDataInitializer(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @PostConstruct
    public void initialize() {
        LOG.info("Creating default hotel catalog entries");

        // Adding the first hotel
        var hotel1 = hotelService.saveHotel(hotelService.createHotel(
			"Ferienhaus Holzhof",
            "Holzhofgasse 15, 01099",
            Money.of(150, "EUR"),
            "Erleben Sie den Charme der Dresdner Altstadt in diesem modernen Ferienhaus mit Blick auf die Elbe und die Semperoper. Ideal für Kulturreise",
            "/resources/img/ferienhaus1.jpg",
            List.of(ROOM_TYPE_EINZELZIMMER, ROOM_TYPE_DOPPELZIMMER, ROOM_TYPE_SUITE),
            List.of(ROOM_FACILITY_WIFI, "Sauna", ROOM_FACILITY_RESTAURANT),
            DEFAULT_CREATOR
        ));

        // Adding the second hotel
        var hotel2 = hotelService.saveHotel(hotelService.createHotel(
            "Ferienhaus Elbe",
            "Schloßstraße 10, 01067",
            Money.of(200, "EUR"),
            "Genießen Sie den historischen Charme von Dresden in diesem gemütlichen Ferienhaus. Ideal für Familien und Entspannung in der Natur.",
            "/resources/img/ferienhaus2.jpg",
            List.of(ROOM_TYPE_DOPPELZIMMER, ROOM_TYPE_JUNIOR, ROOM_TYPE_PENTHOUSE),
            List.of(ROOM_FACILITY_WIFI, "Bar", "Fitnesscenter"),
            DEFAULT_CREATOR
        ));

        // Adding the third hotel
        var hotel3 = hotelService.saveHotel(hotelService.createHotel(
            "Ferienhaus Gutenberg",
            "Markt 3, 01067",
            Money.of(250, "EUR"),
            "Ein elegantes Ferienhaus im historischen Zentrum von Dresden. Ideal für diejenigen, die Kultur und Ruhe suchen.",
            "/resources/img/ferienhaus3.jpg",
            List.of(ROOM_TYPE_SUITE, ROOM_TYPE_DELUXE, ROOM_TYPE_PENTHOUSE),
            List.of(ROOM_FACILITY_SPA, ROOM_FACILITY_RESTAURANT, ROOM_FACILITY_WIFI),
            DEFAULT_CREATOR
        ));

        // Adding the fourth hotel
        var hotel4 = hotelService.saveHotel(hotelService.createHotel(
            "Ferienhaus Elbterrassen",
            "Elbstraße 14, 01067",
            Money.of(180, "EUR"),
            "Luxuriöses Ferienhaus mit Panoramablick auf die Elbe und das historische Dresden. Ideal für Erholung und Kulturreisen.",
            "/resources/img/ferienhaus4.jpeg",
            List.of(ROOM_TYPE_EINZELZIMMER, ROOM_TYPE_DOPPELZIMMER, ROOM_TYPE_DELUXE),
            List.of(ROOM_FACILITY_WIFI, "Conference Center", ROOM_FACILITY_RESTAURANT),
            DEFAULT_CREATOR
        ));

        // Adding the fifth hotel
        var hotel5 = hotelService.saveHotel(hotelService.createHotel(
            "Ferienhaus Panorama",
            "Am Höhenweg 3, 01324",
            Money.of(220, "EUR"),
            "Genießen Sie einen atemberaubenden Blick über das Elbtal und den Nationalpark. Ideal für Naturfreunde, Wanderer und Erholungssuchende.",
            "/resources/img/ferienhaus5.jpeg",
            List.of(ROOM_TYPE_DOPPELZIMMER, ROOM_TYPE_FAMILIENZIMMER, ROOM_TYPE_JUNIOR),
            List.of(ROOM_FACILITY_WIFI, "Sauna", ROOM_FACILITY_RESTAURANT),
            DEFAULT_CREATOR
        ));

        // Adding the sixth hotel
        var hotel6 = hotelService.saveHotel(hotelService.createHotel(
            "Ferienhaus Elbterrassen Beste Leben",
            "Dresdner Str. 6, 01445",
            Money.of(280, "EUR"),
            "Erleben Sie das charmante Dresden, nur wenige Kilometer von der Altstadt entfernt. Genießen Sie den Blick auf die Weinberge und die sächsische Landschaft.",
            "/resources/img/ferienhaus6.jpg",
            List.of(ROOM_TYPE_SUITE, ROOM_TYPE_DELUXE, ROOM_TYPE_PENTHOUSE),
            List.of(ROOM_FACILITY_SPA, "Swimming Pool", ROOM_FACILITY_WIFI),
            DEFAULT_CREATOR
        ));

        // Log the IDs of the created hotels
        LOG.info("Created hotels with IDs: {}, {}, {}, {}, {}, {}",
                hotel1.getId(), hotel2.getId(), hotel3.getId(), hotel4.getId(), hotel5.getId(), hotel6.getId());
    }
}