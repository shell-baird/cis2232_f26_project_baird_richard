package ca.hccis.osrsapplication.service;

import ca.hccis.osrsapplication.entity.Customer;
import ca.hccis.osrsapplication.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

/**
 * Service class responsible for managing customer information
 * and enforcing business rules within the OSRS Gold Management
 * application.
 *
 * Provides shared business operations for MVC, REST and GraphQL,
 * allowing each controller to use the same business logic without
 * duplicating code.
 *
 * Communicates with CustomerRepository to retrieve, create,
 * update and delete customer records in the MySQL database.
 *
 * @author RB
 * @date 17/12/2026
 */
@Service
public class CustomerService {

    /**
     * Repository used to perform customer database operations.
     */
    private final CustomerRepository repository;

    /**
     * Constructor used to inject the customer repository.
     *
     * Spring automatically provides the repository instance
     * through dependency injection.
     *
     * @param repository the customer repository
     */
    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    /**
     * Retrieves a list of customers based on a search term.
     *
     * If no search term is provided, all customers are returned.
     * Otherwise, customers are searched using partial,
     * case-insensitive username or character name matching.
     *
     * @param search the username or character name to search for
     * @return a list of matching customers
     */
    public List<Customer> list(String search) {

        // Return all customers if the search field is empty.
        // Otherwise, search by username or character name.
        return search == null || search.isBlank()
                ? repository.findAll()
                : repository
                .findByUserNameContainingIgnoreCaseOrCharacterNameContainingIgnoreCase(
                        search, search);
    }

    /**
     * Retrieves an individual customer using their username.
     *
     * The search is case-insensitive. If the customer does not
     * exist, a 404 Not Found exception is thrown.
     *
     * @param username the username of the customer
     * @return the matching customer
     * @throws ResponseStatusException if the customer is not found
     */
    public Customer get(String username) {

        return repository.findByUserNameIgnoreCase(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));
    }

    /**
     * Validates the business rules associated with a gold purchase.
     *
     * Customers must purchase a minimum of 1,000 gold.
     * Missing purchase amounts are also considered invalid.
     *
     * @param customer the customer whose purchase is being validated
     * @throws ResponseStatusException if the purchase amount
     *         is missing or below the minimum requirement
     */
    public void validateBusiness(Customer customer) {

        // Ensure the customer has entered at least 1,000 gold.
        if (customer.getGoldPurchaseAmount() == null
                || customer.getGoldPurchaseAmount() < 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum order is 1000 gold");
        }
    }

    /**
     * Creates a new customer record in the database.
     *
     * Business validation is performed before saving the customer.
     * The username must also be unique to prevent duplicate
     * customer accounts.
     *
     * @param customer the customer to be added
     * @return the saved customer, including the generated ID
     * @throws ResponseStatusException if business validation fails
     *         or the username already exists
     */
    @Transactional
    public Customer add(Customer customer) {

        // Validate the customer's gold purchase amount.
        validateBusiness(customer);

        // Prevent duplicate usernames from being registered.
        if (repository.findByUserNameIgnoreCase(
                customer.getUserName()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        // Save the customer and synchronize changes with the database.
        return repository.saveAndFlush(customer);
    }

    /**
     * Updates an existing customer's information.
     *
     * The supplied information is validated before updating
     * the existing customer record.
     *
     * The original username and database ID are preserved.
     *
     * @param username the username of the customer being updated
     * @param input the customer object containing updated information
     * @return the updated customer
     * @throws ResponseStatusException if validation fails
     *         or the customer cannot be found
     */
    @Transactional
    public Customer update(String username, Customer input) {

        // Validate the updated gold purchase amount.
        validateBusiness(input);

        // Retrieve the existing customer from the database.
        Customer customer = get(username);

        // Update the customer's editable information.
        customer.setCharacterName(input.getCharacterName());
        customer.setUserEmail(input.getUserEmail());
        customer.setUserAddress(input.getUserAddress());
        customer.setGoldPurchaseAmount(input.getGoldPurchaseAmount());

        // Save the updated customer information.
        return repository.saveAndFlush(customer);
    }

    /**
     * Deletes an existing customer from the database.
     *
     * The customer is first retrieved using their username.
     * If the customer does not exist, a 404 Not Found exception
     * is thrown by the get method.
     *
     * @param username the username of the customer being deleted
     * @throws ResponseStatusException if the customer cannot be found
     */
    @Transactional
    public void delete(String username) {

        // Retrieve and delete the existing customer.
        repository.delete(get(username));
    }
}