package de.elbtalgenuss.user;

import jakarta.persistence.*;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

/**
 * Represents a user in the system, encapsulating details such as their name, address,
 * role, and associated user account. A user can be locked, deleted, and restored.
 * This entity serves as the aggregate root for the user domain.
 */
@Entity
public class User extends AbstractAggregateRoot<de.elbtalgenuss.user.User.UserIdentifier> {

	@EmbeddedId
	private de.elbtalgenuss.user.User.UserIdentifier id = new de.elbtalgenuss.user.User.UserIdentifier();

	private String name;
	private String address;

	@Enumerated(EnumType.STRING)
	private de.elbtalgenuss.user.User.Role role;

	private boolean locked;
	private boolean deleted = false;

	@OneToOne
	private UserAccount userAccount;

	/**
	 * Default constructor for User.
	 */
	public User() {}

	/**
	 * Constructs a new User with the given details.
	 *
	 * @param userAccount the SalesPoint user account associated with the user
	 * @param name        the name of the user
	 * @param address     the address of the user
	 * @param role        the role assigned to the user
	 */
	public User(UserAccount userAccount, String name, String address, de.elbtalgenuss.user.User.Role role) {
		this.userAccount = userAccount;
		this.name = name;
		this.address = address;
		this.role = role;
		this.locked = true;
	}

	/**
	 * Gets the identifier of the user.
	 *
	 * @return the user identifier
	 */
	@Override
	public de.elbtalgenuss.user.User.UserIdentifier getId() {
		return id;
	}

	/**
	 * Sets the identifier of the user.
	 *
	 * @param id the new user identifier
	 */
	public void setId(de.elbtalgenuss.user.User.UserIdentifier id) {
		this.id = id;
	}

	/**
	 * Gets the name of the user.
	 *
	 * @return the name of the user
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name of the user.
	 *
	 * @param name the new name for the user
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Gets the address of the user.
	 *
	 * @return the address of the user
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * Sets the address of the user.
	 *
	 * @param address the new address for the user
	 */
	public void setAddress(String address) {
		this.address = address;
	}

	/**
	 * Gets the role assigned to the user.
	 *
	 * @return the user's role
	 */
	public de.elbtalgenuss.user.User.Role getRole() {
		return role;
	}

	/**
	 * Sets the role for the user.
	 *
	 * @param role the new role for the user
	 */
	public void setRole(de.elbtalgenuss.user.User.Role role) {
		this.role = role;
	}

	/**
	 * Gets the user account associated with this user.
	 *
	 * @return the user account
	 */
	public UserAccount getUserAccount() {
		return userAccount;
	}

	/**
	 * Checks if the user is marked as deleted.
	 *
	 * @return true if the user is deleted, false otherwise
	 */
	public boolean isDeleted() {
		return deleted;
	}

	/**
	 * Marks the user as deleted.
	 */
	public void markAsDeleted() {
		this.deleted = true;
	}

	/**
	 * Restores the user from a deleted state.
	 */
	public void restore() {
		this.deleted = false;
	}

	/**
	 * Checks if the user is locked.
	 *
	 * @return true if the user is locked, false otherwise
	 */
	public boolean isLocked() {
		return locked;
	}

	/**
	 * Unlocks the user, allowing them to perform actions.
	 */
	public void unlock() {
		this.locked = false;
	}

	/**
	 * Locks the user, preventing them from performing actions.
	 */
	public void lock() {
		this.locked = true;
	}

	/**
	 * Embeddable class representing the unique identifier for a User.
	 * This class implements the Identifier interface and provides methods
	 * for equality checks and string representation.
	 */
	@Embeddable
	public static final class UserIdentifier implements Identifier, Serializable {

		@Serial
		private static final long serialVersionUID = 7740660930809051850L;
		private UUID identifier;

		/**
		 * Default constructor that generates a new random UUID.
		 */
		public UserIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		/**
		 * Constructs a UserIdentifier from a string representation of a UUID.
		 *
		 * @param identifier the string representation of the UUID
		 */
		public UserIdentifier(String identifier) {
			this.identifier = UUID.fromString(identifier);
		}

		/**
		 * Constructs a UserIdentifier from a UUID.
		 *
		 * @param identifier the UUID to use as the identifier
		 */
		public UserIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		/**
		 * Gets the UUID of this UserIdentifier.
		 *
		 * @return the UUID of the identifier
		 */
		public UUID getIdentifier() {
			return identifier;
		}

		/**
		 * Computes the hash code for this identifier.
		 *
		 * @return the hash code of the identifier
		 */
		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + (identifier == null ? 0 : identifier.hashCode());
			return result;
		}

		/**
		 * Compares this identifier to another object for equality.
		 *
		 * @param obj the object to compare with
		 * @return true if the identifiers are equal, false otherwise
		 */
		@Override
		public boolean equals(Object obj) {
			if (this == obj) {
				return true;
			}
			if (!(obj instanceof de.elbtalgenuss.user.User.UserIdentifier that)) {
				return false;
			}
			return this.identifier.equals(that.identifier);
		}

		/**
		 * Returns a string representation of this identifier.
		 *
		 * @return the string representation of the identifier
		 */
		@Override
		public String toString() {
			return identifier.toString();
		}
	}

	/**
	 * Enum representing the possible roles a user can have.
	 */
	public enum Role {
		TENANT, LANDLORD, EVENTEMPLOYEES, ADMIN
	}
}
