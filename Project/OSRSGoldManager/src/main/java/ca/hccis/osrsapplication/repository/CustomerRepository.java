package ca.hccis.osrsapplication.repository;

import ca.hccis.osrsapplication.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

/**
 * Repository interface responsible for accessing customer
 * information stored in the MySQL database.
 *
 * Extends JpaRepository to provide standard database operations,
 * including creating, retrieving, updating and deleting customers.
 *
 * Custom query methods allow customers to be located using
 * their username or OSRS character name.
 *
 * @author RB
 * @date 17/12/2026
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Searches for an individual customer using their username.
     *
     * The search is case-insensitive and is used to locate
     * existing customers and support duplicate username validation.
     *
     * @param userName the username to search for
     * @return an Optional containing the customer if found,
     *         otherwise an empty Optional
     */
    Optional<Customer> findByUserNameIgnoreCase(String userName);

    /**
     * Searches for customers using partial matches against
     * their username or OSRS character name.
     *
     * Both search conditions are case-insensitive.
     * A customer is returned if either condition matches.
     *
     * @param username the full or partial username to search for
     * @param character the full or partial character name to search for
     * @return a list of matching customers, or an empty list
     *         if no customers are found
     */
    List<Customer> findByUserNameContainingIgnoreCaseOrCharacterNameContainingIgnoreCase(
            String username, String character);
}