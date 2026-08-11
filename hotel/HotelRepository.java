package de.elbtalgenuss.hotel;

import de.elbtalgenuss.event.Event;
import de.elbtalgenuss.location.Location;
import org.javamoney.moneta.Money;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.catalog.Catalog;
import org.salespointframework.catalog.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRepository extends Catalog<Hotel> {
    Optional<Hotel> findById(Product.ProductIdentifier id);
    List<Hotel> findAllByOwner(String owner);

    void deleteById(@NotNull Product.ProductIdentifier id);
}