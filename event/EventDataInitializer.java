package de.elbtalgenuss.event;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.javamoney.moneta.Money;

@Component
public class EventDataInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(EventDataInitializer.class);

    private static final String LOREM_IPSUM = "Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet.";
    private static final String EVENT_OWNER = "event";
    private static final String ALT_MARKT_ADDRESS = "Altmarkt 24, 01067";
    private static final String PLACEHOLDER = "PLACEHOLDER";

    // Load customizable image path from application.properties or YAML
    @Value("${event.resource.image.path:/resources/img/default.png}")
    private String resourceImagePath;

    private final EventService eventService;

    public EventDataInitializer(EventService eventService) {
        this.eventService = eventService;
    }

    @PostConstruct
    public void initialize() {

        LOG.info("Creating default event catalog entries.");

        LocalDateTime now = LocalDateTime.now();

        eventService.saveEvent(eventService.createSmallEvent(
            "Striezelmarkt Dresden",
            LOREM_IPSUM,
            "/resources/img/alaunpark.png",
            now.plus(1, ChronoUnit.MONTHS),
            now.plus(2, ChronoUnit.MONTHS),
            "Altmarkt 25, 01067",
            true,
            "joemama"
        ));

        eventService.saveEvent(eventService.createSmallEvent(
            "Augustusmarkt Dresden",
            LOREM_IPSUM,
            "/resources/img/garten.png",
            now.plus(1, ChronoUnit.MONTHS),
            now.plus(3, ChronoUnit.MONTHS),
            "Neustädter Markt 14, 01097",
            true,
            EVENT_OWNER
        ));

        eventService.saveEvent(eventService.createBigEvent(
            "AMAZONIEN - Panometer Dresden",
            "Die Ausstellung \"Amazonien\" im Panometer Dresden, gestaltet von dem renommierten Künstler Yadegar Asisi, bietet eine einmalige Gelegenheit, in die atemberaubende Welt des größten tropischen Regenwaldes der Erde einzutauchen.",
            "/resources/img/semper.png",
            now.plus(1, ChronoUnit.WEEKS),
            now.plus(1, ChronoUnit.YEARS),
            "Gasanstaltstraße 8, 01237",
            200,
            Money.of(12, "EUR"),
            EVENT_OWNER
        ));

        for (int i = 0; i < 5; i++) {
            eventService.saveEvent(eventService.createBigEvent(
                PLACEHOLDER,
                LOREM_IPSUM,
                resourceImagePath, // Use configurable path
                now.plus(1, ChronoUnit.DAYS),
                now.plus(2, ChronoUnit.WEEKS),
                ALT_MARKT_ADDRESS,
                100,
                Money.of(40, "EUR"),
                EVENT_OWNER
            ));
        }
    }
}