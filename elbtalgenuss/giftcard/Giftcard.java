package de.elbtalgenuss.giftcard;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
public class Giftcard {

	@Id
	@GeneratedValue
	private Long id;

	private String code;
	private double balance;
	private boolean redeemed;

	private static final double EPSILON = 1e-6; // Threshold for floating-point comparisons

	/**
	 * Constructs a new gift card with the specified balance.
	 *
	 * @param balance The initial balance for the gift card.
	 * @throws IllegalArgumentException if the balance is less than or equal to 0.
	 */
	public Giftcard(double balance) {
		if (balance <= 0) {
			throw new IllegalArgumentException("Balance must be greater than 0");
		}
		this.code = UUID.randomUUID().toString();
		this.balance = balance;
		this.redeemed = false;
	}

	/**
	 * Protected default constructor for JPA.
	 */
	protected Giftcard() {}

	/**
	 * Retrieves the unique code of the gift card.
	 *
	 * @return The unique gift card code.
	 */
	public String getCode() {
		return code;
	}

	/**
	 * Retrieves the current balance of the gift card.
	 *
	 * @return The current balance.
	 */
	public double getBalance() {
		return balance;
	}

	/**
	 * Checks whether the gift card has been fully redeemed.
	 *
	 * @return {@code true} if the gift card is redeemed, otherwise {@code false}.
	 */
	public boolean isRedeemed() {
		return redeemed;
	}

	/**
	 * Deducts a specified amount from the gift card balance.
	 *
	 * @param amount The amount to deduct.
	 * @throws IllegalArgumentException if the amount is greater than the current balance.
	 */
	public void deductBalance(double amount) {
		if (amount > balance) {
			throw new IllegalArgumentException("Insufficient balance");
		}
		this.balance -= amount;
		if (Math.abs(this.balance) < EPSILON) {
			this.balance = 0;
			this.redeemed = true;
		}
	}

	/**
	 * Adds a specified amount to the gift card balance.
	 *
	 * @param amount The amount to add.
	 * @throws IllegalArgumentException if the amount is less than or equal to 0.
	 */
	public void addBalance(double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Amount must be greater than 0");
		}
		this.balance += amount;
		this.redeemed = false;
	}
}
