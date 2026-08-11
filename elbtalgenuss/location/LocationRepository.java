package de.elbtalgenuss.location;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

	Optional<Location> findByStreetNameAndHouseNumberAndZipCode(String streetName, String houseNumber, String zipCode);

	Optional<Location> findByStreetNameAndZipCode(String streetName, String zipCode);

}