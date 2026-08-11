package de.elbtalgenuss.user;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/**
 * A form used for capturing the registration information of a new {@code User}.
 * This class stores the required fields for creating a new user, which are validated
 * before the creation process.
 *
 * The class contains fields for the user's name, password, address, and role, and is used
 * by the {@link UserManagement} class to create a new user.
 */
public class RegistrationForm {

	private final @NotEmpty @Size(min = 3, max = 8) String name;
	private final @NotEmpty @Size(min = 3, max = 8) String password;
	private final @NotEmpty @Size(min = 3, max = 8) String address;
	private final de.elbtalgenuss.user.User.Role role;

	/**
	 * Constructs a new {@code RegistrationForm} object.
	 *
	 * @param name the name of the new user (must be between 3 and 8 characters)
	 * @param password the password for the new user (must be between 3 and 8 characters)
	 * @param address the address of the new user (must be between 3 and 8 characters)
	 * @param role the role assigned to the new user (e.g., TENANT, LANDLORD, ADMIN)
	 */
	public RegistrationForm(String name, String password, String address, de.elbtalgenuss.user.User.Role role) {
		this.name = name;
		this.password = password;
		this.address = address;
		this.role = role;
	}

	/**
	 * Returns the name of the new user.
	 *
	 * @return the name of the user
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns the password for the new user.
	 *
	 * @return the password of the user
	 */
	public String getPassword() {
		return password;
	}

	/**
	 * Returns the address of the new user.
	 *
	 * @return the address of the user
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * Returns the role assigned to the new user.
	 *
	 * @return the role of the user (e.g., TENANT, LANDLORD, ADMIN)
	 */
	public User.Role getRole() {
		return role;
	}
}
