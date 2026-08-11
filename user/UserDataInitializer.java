package de.elbtalgenuss.user;

import java.util.List;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Initializes demo user data when the application starts up. This class is responsible for creating
 * a set of predefined {@link User} objects with sample information.
 * The created users include different roles, such as ADMIN, TENANT, LANDLORD, and EVENTEMPLOYEES.
 * This class implements {@link DataInitializer}, ensuring that demo data is created on application startup.
 */
@Component
@Order(10)
public class UserDataInitializer implements DataInitializer {

	private static final Logger LOG = LoggerFactory.getLogger(UserDataInitializer.class);

	private final org.salespointframework.useraccount.UserAccountManagement userAccountManagement;
	private final UserManagement userManagement;

	/**
	 * Constructs a new {@code UserDataInitializer} with the necessary dependencies.
	 *
	 * @param userAccountManagement the {@link org.salespointframework.useraccount.UserAccountManagement}
	 *                              to manage user accounts
	 * @param userManagement the {@link UserManagement} to manage user-related operations
	 */
	public UserDataInitializer(org.salespointframework.useraccount.UserAccountManagement userAccountManagement, UserManagement userManagement) {
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(userManagement, "UserManagement must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.userManagement = userManagement;
	}

	/**
	 * Initializes demo user accounts. This method creates a set of predefined users with sample data
	 * (such as usernames, roles, and addresses). It will only create users if no admin user exists in
	 * the system (based on the username "admin").
	 */
	@Override
	public void initialize() {
		// Prevent creation if an admin user already exists
		if (userAccountManagement.findByUsername("admin").isPresent()) {
			return;
		}

		LOG.info("Creating default users.");

		// Password for demo users
		var password = "123";

		// List of predefined users with roles
		List.of(
			new RegistrationForm("admin", password, "Berlin", User.Role.ADMIN),
			new RegistrationForm("Hans", password, "Frankfurt", User.Role.TENANT),
			new RegistrationForm("David", password, "Leipzig", User.Role.LANDLORD),
			new RegistrationForm("Weber", password, "Bonn", User.Role.EVENTEMPLOYEES),
			new RegistrationForm("Becker", password, "Düsseldorf", User.Role.TENANT)
		).forEach(form -> {
			// Create each user and handle potential issues
			User user = userManagement.createUser(form, true);

			if (user.getUserAccount() == null) {
				LOG.error("UserAccount is null for user: " + user.getName());
			} else {
				LOG.info("User created: " + user.getName() + " with UserAccount: " + user.getUserAccount().getUsername());
			}
		});
	}
}
