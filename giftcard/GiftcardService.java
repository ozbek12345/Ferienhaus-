package de.elbtalgenuss.giftcard;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing gift cards. Provides functionality for creating,
 * redeeming, adding balance, retrieving, and using gift cards.
 */
@Service
public class GiftcardService {

	private static final double MAX_BALANCE = 10000.0;

	private final GiftcardRepository giftcardRepository;

	/**
	 * Constructor for GiftcardService.
	 *
	 * @param giftcardRepository The repository for managing gift card persistence.
	 */
	public GiftcardService(GiftcardRepository giftcardRepository) {
		this.giftcardRepository = giftcardRepository;
	}

	/**
	 * Creates a new gift card with the specified balance.
	 *
	 * @param balance The balance for the gift card.
	 * @return The created Giftcard object.
	 * @throws IllegalArgumentException If the balance is less than or equal to 0
	 *                                  or greater than the maximum allowed balance.
	 */
	public Giftcard createGiftcard(double balance) {
		if (balance <= 0) {
			throw new IllegalArgumentException("Balance must be greater than 0");
		}
		if (balance > MAX_BALANCE) {
			throw new IllegalArgumentException("Balance must not exceed " + MAX_BALANCE + "€");
		}
		Giftcard giftCard = new Giftcard(balance);
		return giftcardRepository.save(giftCard);
	}

	/**
	 * Redeems a gift card for a given booking price. This method deducts the appropriate amount
	 * from the gift card balance and returns the remaining price of the booking.
	 *
	 * <p>If the gift card balance is greater than or equal to the booking price, the full booking price
	 * is deducted, leaving the remaining price as 0. If the gift card balance is less than the booking price,
	 * the entire gift card balance is used, and the remaining price reflects the leftover amount to be paid.</p>
	 *
	 * @param code        The unique code of the gift card to be redeemed.
	 * @param bookingPrice The total price of the booking.
	 * @return The remaining booking price after applying the gift card balance.
	 * @throws IllegalArgumentException If the booking price is less than or equal to 0.
	 * @throws IllegalArgumentException If the gift card code is invalid or the gift card has no balance left.
	 */
	public double redeemGiftcard(String code, double bookingPrice) {
		if (bookingPrice <= 0) {
			throw new IllegalArgumentException("Booking price must be greater than 0");
		}

		Optional<Giftcard> optionalGiftcard = giftcardRepository.findByCode(code);
		if (optionalGiftcard.isEmpty()) {
			throw new IllegalArgumentException("Invalid Gift Card Code");
		}

		Giftcard giftCard = optionalGiftcard.get();
		double giftCardBalance = giftCard.getBalance();

		if (giftCardBalance <= 0) {
			throw new IllegalArgumentException("Gift Card has no balance left");
		}

		double remainingPrice;
		if (giftCardBalance >= bookingPrice) {
			giftCard.deductBalance(bookingPrice);
			remainingPrice = 0;
		} else {
			giftCard.deductBalance(giftCardBalance);
			remainingPrice = bookingPrice - giftCardBalance;
		}

		giftcardRepository.save(giftCard);
		return remainingPrice;
	}


	/**
	 * Adds the specified amount to the gift card with the given code.
	 *
	 * @param code   The code of the gift card.
	 * @param amount The amount to add.
	 * @return An Optional containing the updated Giftcard if successful.
	 * @throws IllegalArgumentException If the amount is less than or equal to 0,
	 *                                  or if the gift card code is invalid.
	 */
	public Optional<Giftcard> addBalance(String code, double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Amount to add must be greater than 0");
		}

		Optional<Giftcard> optionalGiftcard = giftcardRepository.findByCode(code);
		if (optionalGiftcard.isEmpty()) {
			throw new IllegalArgumentException("Invalid Gift Card Code");
		}

		Giftcard giftCard = optionalGiftcard.get();
		giftCard.addBalance(amount);
		return Optional.of(giftcardRepository.save(giftCard));
	}

	/**
	 * Retrieves a gift card by its code.
	 *
	 * @param code The code of the gift card.
	 * @return An Optional containing the Giftcard if found, or empty if not found.
	 */
	public Optional<Giftcard> getGiftcardByCode(String code) {
		return giftcardRepository.findByCode(code);
	}

	/**
	 * Retrieves all gift cards.
	 *
	 * @return A list of all Giftcard objects.
	 */
	public List<Giftcard> getAllGiftcards() {
		return (List<Giftcard>) giftcardRepository.findAll();
	}
}
