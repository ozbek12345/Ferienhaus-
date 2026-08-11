package de.elbtalgenuss.user;

import de.elbtalgenuss.user.User.UserIdentifier;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.util.Streamable;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.Optional;

/**
 * Repository interface for performing CRUD operations on {@link User} entities.
 * Extends {@link CrudRepository} to provide basic persistence functionality.
 * Includes custom queries to find users based on specific criteria, including
 * those that are not deleted.
 */
interface UserRepository extends CrudRepository<User, UserIdentifier> {

	/**
	 * Returns all non-deleted users in the repository as a streamable collection.
	 *
	 * @return a streamable collection of all non-deleted users
	 */
	@Override
	@NonNull
	@Query("SELECT u FROM User u WHERE u.deleted = false")
	Streamable<User> findAll();

	/**
	 * Finds a user by their identifier, excluding deleted users.
	 *
	 * @param id the identifier of the user to find
	 * @return an {@link Optional} containing the user if found, or empty if not
	 */
	@Override
	@NonNull
	@Query("SELECT u FROM User u WHERE u.id = :id AND u.deleted = false")
	Optional<User> findById(@Param("id") UserIdentifier id);

	/**
	 * Finds a user by their username in the user account, excluding deleted users.
	 *
	 * @param username the username of the user to find
	 * @return an {@link Optional} containing the user if found, or empty if not
	 */
	@NonNull
	@Query("SELECT u FROM User u WHERE u.userAccount.username = :username AND u.deleted = false")
	Optional<User> findByUserAccount_Username(@Param("username") String username);

	/**
	 * Finds a user by their username in the user account, including deleted users.
	 *
	 * @param username the username of the user to find
	 * @return an {@link Optional} containing the user if found, or empty if not
	 */
	@Query("SELECT u FROM User u WHERE u.userAccount.username = :username")
	Optional<User> findUserIncludingDeleted(@Param("username") String username);
}
