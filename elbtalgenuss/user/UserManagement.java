package de.elbtalgenuss.user;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.util.Streamable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Optional;

/**
 * Service class for managing {@link User} entities. This class handles user creation, authentication,
 * password management, and user updates. It integrates with {@link UserAccountManagement} for managing
 * user accounts and with {@link UserRepository} for persisting and querying users in the database.
 */
@Service
@Transactional
public class UserManagement {

	private final UserRepository users;
	private final UserAccountManagement userAccounts;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Constructs a new {@code UserManagement} service.
	 *
	 * @param users the {@link UserRepository} for managing users in the database
	 * @param userAccounts the {@link UserAccountManagement} for managing user accounts
	 * @param passwordEncoder the {@link PasswordEncoder} for password encoding
	 */
	public UserManagement(UserRepository users,
						  @Qualifier("persistentUserAccountManagement") UserAccountManagement userAccounts,
						  PasswordEncoder passwordEncoder) {
		Assert.notNull(users, "UserRepository must not be null!");
		Assert.notNull(userAccounts, "UserAccountManagement must not be null!");
		Assert.notNull(passwordEncoder, "PasswordEncoder must not be null!");

		this.users = users;
		this.userAccounts = userAccounts;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * Creates a new {@code User} based on the provided registration form, and optionally unlocks the user.
	 *
	 * @param form the registration form containing user details
	 * @param unlock whether the user should be unlocked immediately after creation
	 * @return the created {@link User}
	 */
	public User createUser(RegistrationForm form, boolean unlock) {
		Assert.notNull(form, "Registration form must not be null!");

		// Create user account
		var password = UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccounts.create(form.getName(), password, Role.of(form.getRole().toString()));

		// Create user entity
		User user = new User(userAccount, form.getName(), form.getAddress(), form.getRole());

		// Lock or unlock user
		if (unlock) {
			user.unlock();
		} else {
			user.lock();
		}

		// Save user to repository
		return users.save(user);
	}

	/**
	 * Creates a new {@code User} based on the provided registration form, with the user locked by default.
	 *
	 * @param form the registration form containing user details
	 * @return the created {@link User}
	 */
	public User createUser(RegistrationForm form) {
		return createUser(form, false);
	}

	/**
	 * Authenticates a user by comparing the provided username and password with stored values.
	 * The method checks if the user exists, is not locked, and the provided password matches.
	 *
	 * @param username the username of the user to authenticate
	 * @param password the password to authenticate the user
	 * @return true if the user is successfully authenticated, otherwise false
	 */
	public boolean authenticate(String username, String password) {
		Optional<User> userOptional = findByUsername(username);

		if (userOptional.isEmpty()) {
			return false;
		}

		User user = userOptional.get();

		if (user.isLocked()) {
			return false;
		}

		return passwordEncoder.matches(password, user.getUserAccount().getPassword().toString());
	}

	/**
	 * Changes the password for the specified user.
	 *
	 * @param user the {@link User} whose password is to be changed
	 * @param newPassword the new password for the user
	 */
	public void changePassword(User user, String newPassword) {
		Assert.notNull(user, "User must not be null!");
		Assert.hasText(newPassword, "New password must not be empty!");

		var userAccount = user.getUserAccount();
		userAccounts.changePassword(userAccount, UnencryptedPassword.of(newPassword));
		users.save(user);
	}

	/**
	 * Saves the specified user to the repository.
	 *
	 * @param user the {@link User} to be saved
	 */
	public void save(User user) {
		users.save(user);
	}

	/**
	 * Finds all non-admin users in the repository.
	 *
	 * @return a streamable collection of all non-admin users
	 */
	public Streamable<User> findAllNonAdmin() {
		return users.findAll()
			.filter(user -> user.getRole() != User.Role.ADMIN);
	}

	/**
	 * Updates the details of an existing user based on the provided registration form.
	 *
	 * @param user the {@link User} to be updated
	 * @param form the registration form containing new user details
	 */
	public void updateUser(User user, RegistrationForm form) {
		if (form.getName() != null) {
			user.setName(form.getName());
		}
		if (form.getPassword() != null) {
			changePassword(user, form.getPassword());
		}

		if (form.getAddress() != null) {
			user.setAddress(form.getAddress());
		}

		save(user);
	}

	/**
	 * Finds a user by their username.
	 *
	 * @param username the username of the user to find
	 * @return an {@link Optional} containing the user if found, or empty if not
	 */
	public Optional<User> findByUsername(String username) {
		return users.findByUserAccount_Username(username);
	}

	/**
	 * Unlocks a user by their identifier.
	 *
	 * @param userIdentifier the identifier of the user to unlock
	 */
	public void unlockUser(User.UserIdentifier userIdentifier) {
		User user = users.findById(userIdentifier)
			.orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userIdentifier));
		user.unlock();
		users.save(user);
	}

	/**
	 * Marks a user as deleted by their identifier. Admin users cannot be deleted.
	 *
	 * @param userIdentifier the identifier of the user to delete
	 * @throws UnsupportedOperationException if attempting to delete an admin user
	 */
	public void deleteUser(User.UserIdentifier userIdentifier) {
		User user = users.findById(userIdentifier)
			.orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userIdentifier));
		if (user.getRole() == User.Role.ADMIN) {
			throw new UnsupportedOperationException("Cannot delete an admin user.");
		}
		user.markAsDeleted();
		users.save(user);
	}
}
