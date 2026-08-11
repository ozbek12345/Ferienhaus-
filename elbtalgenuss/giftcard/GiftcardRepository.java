package de.elbtalgenuss.giftcard;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface GiftcardRepository extends CrudRepository<Giftcard, Long> {
	Optional<Giftcard> findByCode(String code);
}
