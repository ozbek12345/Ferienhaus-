package de.elbtalgenuss.user;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

/**
 * Controller for managing user-related actions such as registration, login, profile management,
 * user restoration, and admin operations (e.g., unlocking and deleting users).
 */
@Controller
public class UserController {

	private final UserManagement userManagement;
	private final UserRepository userRepository;

	/**
	 * Constructs a UserController with the provided UserManagement and UserRepository services.
	 *
	 * @param userManagement the service responsible for user-related business logic
	 * @param userRepository the repository for accessing user data
	 */
	public UserController(UserManagement userManagement, UserRepository userRepository) {
		Assert.notNull(userManagement, "UserManagement must not be null!");
		this.userManagement = userManagement;
		this.userRepository = userRepository;
	}

	/**
	 * Displays the login page with an optional error message.
	 *
	 * @param error an optional error message to display on the login page
	 * @param model the model used to pass data to the view
	 * @return the login view template name
	 */
	@GetMapping("/login")
	public String showLoginPage(@RequestParam(value = "error", required = false) String error, Model model) {
		if ("locked".equals(error)) {
			model.addAttribute("errorMessage", "Dieser Benutzer ist gesperrt.");
		} else if ("badCredentials".equals(error)) {
			model.addAttribute("errorMessage", "Ungültiger Benutzername oder Passwort.");
		}
		return "login";
	}

	/**
	 * Handles the user registration process by validating the registration form and either creating
	 * a new user or restoring an existing deleted user.
	 *
	 * @param form the registration form containing the user data
	 * @param result the validation result that contains any validation errors
	 * @return the view name to navigate to after registration
	 */
	@PostMapping("/register")
	public String registerNew(@Valid RegistrationForm form, Errors result) {
		if (result.hasErrors()) {
			return "register";
		}

		Optional<User> existingUser = userRepository.findUserIncludingDeleted(form.getName());
		if (existingUser.isPresent()) {
			User user = existingUser.get();
			if (user.isDeleted()) {
				// Restore the logically deleted user
				user.restore();
				userManagement.updateUser(user, form);
				return "redirect:/login";
			} else {
				// The user already exists and is not deleted
				result.rejectValue("username", "error.username", "Der Benutzername ist bereits vergeben.");
				return "register";
			}
		}

		userManagement.createUser(form);
		return "redirect:/login";
	}

	/**
	 * Restores a deleted user based on the provided username.
	 *
	 * @param username the username of the user to restore
	 * @return a response indicating the result of the restore operation
	 */
	@PostMapping("/restoreUser")
	public ResponseEntity<String> restoreUser(@RequestParam String username) {
		Optional<User> userOpt = userRepository.findUserIncludingDeleted(username);
		if (userOpt.isPresent()) {
			User user = userOpt.get();
			if (user.isDeleted()) {
				user.restore();
				userManagement.save(user);
				return ResponseEntity.ok("User restored successfully");
			} else {
				return ResponseEntity.badRequest().body("User is already active");
			}
		}
		return ResponseEntity.badRequest().body("User not found");
	}

	/**
	 * Displays the registration page with an empty form.
	 *
	 * @param model the model used to pass data to the view
	 * @return the registration view template name
	 */
	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("registrationForm", new RegistrationForm(null, null, null, null)); // Initialize empty form
		return "register";
	}

	/**
	 * Displays the user's profile page if authenticated.
	 *
	 * @param model the model used to pass data to the view
	 * @param principal the authenticated user's principal
	 * @return the profile view template name
	 */
	@GetMapping("/profile")
	@PreAuthorize("isAuthenticated()")
	public String showProfile(Model model, Principal principal) {
		String username = principal.getName();
		Optional<User> userOptional = userManagement.findByUsername(username);

		if (userOptional.isEmpty()) {
			throw new IllegalArgumentException("User not found for username: " + username);
		}

		User user = userOptional.get();
		model.addAttribute("user", user);

		return "profile";
	}

	/**
	 * Displays the user's profile editing page if authenticated.
	 *
	 * @param model the model used to pass data to the view
	 * @param principal the authenticated user's principal
	 * @return the profile-edit view template name
	 */
	@GetMapping("/profile/edit")
	@PreAuthorize("isAuthenticated()")
	public String showProfileEdit(Model model, Principal principal) {
		String username = principal.getName();
		Optional<User> userOptional = userManagement.findByUsername(username);

		if (userOptional.isEmpty()) {
			throw new IllegalArgumentException("User not found for username: " + username);
		}

		User user = userOptional.get();
		model.addAttribute("user", user);
		return "profile-edit";
	}

	/**
	 * Handles the profile update process including updating the address and password.
	 *
	 * @param address the new address to set
	 * @param newPassword the new password to set (can be empty)
	 * @param confirmPassword the confirmation of the new password
	 * @param principal the authenticated user's principal
	 * @param model the model used to pass data to the view
	 * @return the view name to navigate to after updating the profile
	 */
	@PostMapping("/profile/edit")
	@PreAuthorize("isAuthenticated()")
	public String updateProfile(
		@RequestParam("address") String address,
		@RequestParam("newPassword") String newPassword,
		@RequestParam("confirmPassword") String confirmPassword,
		Principal principal,
		Model model) {

		String username = principal.getName();
		Optional<User> userOptional = userManagement.findByUsername(username);

		if (userOptional.isEmpty()) {
			throw new IllegalArgumentException("User not found for username: " + username);
		}

		User user = userOptional.get();
		if (address.length() < 3 || address.length() > 8) {
			model.addAttribute("error", "Die Adresse muss zwischen 3 und 8 Zeichen lang sein.");
			model.addAttribute("user", user);
			return "profile-edit";
		}

		if (!newPassword.isEmpty() && (newPassword.length() < 3 || newPassword.length() > 8)) {
			model.addAttribute("error", "Das Passwort muss zwischen 3 und 8 Zeichen lang sein.");
			model.addAttribute("user", user);
			return "profile-edit";
		}
		if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
			model.addAttribute("error", "Die neuen Passwörter stimmen nicht überein.");
			model.addAttribute("user", user);
			return "profile-edit";
		}

		user.setAddress(address);

		if (!newPassword.isEmpty()) {
			userManagement.changePassword(user, newPassword);
		}

		userManagement.save(user);

		model.addAttribute("success", "Profil erfolgreich aktualisiert.");
		return "redirect:/profile";
	}

	/**
	 * Displays a list of users who are not administrators. Accessible only by admins.
	 *
	 * @param model the model used to pass data to the view
	 * @return the users view template name
	 */
	@GetMapping("/users")
	@PreAuthorize("hasRole('ADMIN')")
	public String users(Model model) {
		model.addAttribute("UserList", userManagement.findAllNonAdmin());
		return "users";
	}

	/**
	 * Unlocks a user account by the provided user ID. Accessible only by admins.
	 *
	 * @param userId the ID of the user to unlock
	 * @return the view name to navigate to after unlocking the user
	 */
	@PostMapping("/unlockUser/{userId}")
	@PreAuthorize("hasRole('ADMIN')")
	public String unlockUser(@PathVariable("userId") String userId) {
		User.UserIdentifier userIdentifier = new User.UserIdentifier(UUID.fromString(userId));
		userManagement.unlockUser(userIdentifier);
		return "redirect:/users";
	}

	/**
	 * Deletes a user account by the provided user ID. Accessible only by admins.
	 *
	 * @param userId the ID of the user to delete
	 * @return the view name to navigate to after deleting the user
	 */
	@PostMapping("/deleteUser/{userId}")
	@PreAuthorize("hasRole('ADMIN')")
	public String deleteUser(@PathVariable("userId") String userId) {
		User.UserIdentifier userIdentifier = new User.UserIdentifier(UUID.fromString(userId));
		userManagement.deleteUser(userIdentifier);
		return "redirect:/users";
	}
}
