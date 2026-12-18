package ca.hccis.osrsapplication.controllers.rest;

import ca.hccis.osrsapplication.entity.Customer;
import ca.hccis.osrsapplication.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.*;

/**
 * REST controller responsible for customer management
 * and sales reporting within the OSRS Gold Management
 * application.
 *
 * Provides REST API endpoints for creating, retrieving,
 * updating, searching and deleting customer records.
 *
 * Also provides sales summary statistics and a secured
 * endpoint requiring JWT authentication.
 *
 * CustomerService is used to perform business validation
 * and customer database operations.
 *
 * @author RB
 * @date 17/12/2026
 */
@RestController
@RequestMapping("/api")
public class ReportsController {

    /**
     * Service responsible for customer management
     * and business validation.
     */
    private final CustomerService service;

    /**
     * Constructor used to inject the customer service.
     *
     * @param service the customer service
     */
    public ReportsController(CustomerService service) {
        this.service = service;
    }

    /**
     * Retrieves a list of customer records.
     *
     * If a search term is provided, customers are searched
     * using their username or OSRS character name.
     *
     * If no search term is provided, all customers are returned.
     *
     * @param search the optional customer search term
     * @return a list of matching customers
     */
    @GetMapping("/users")
    public List<Customer> getUsers(
            @RequestParam(required = false) String search) {

        // Retrieve all customers or matching search results.
        return service.list(search);
    }

    /**
     * Retrieves an individual customer using their username.
     *
     * If the customer does not exist, the service returns
     * a 404 Not Found error through an exception.
     *
     * @param username the username of the requested customer
     * @return the matching customer
     */
    @GetMapping("/users/{username}")
    public Customer getUser(@PathVariable String username) {

        return service.get(username);
    }

    /**
     * Creates a new customer record in the database.
     *
     * The submitted JSON data is converted into a Customer
     * object and validated before being passed to the service.
     *
     * A successful request returns HTTP status 201 Created.
     *
     * @param customer the customer information submitted
     *                 in the request body
     * @return the newly created customer
     */
    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer add(@Valid @RequestBody Customer customer) {

        // Validate and save the new customer.
        return service.add(customer);
    }

    /**
     * Updates an existing customer's information.
     *
     * The username supplied in the URL identifies the
     * customer being updated.
     *
     * The submitted customer information is validated
     * before the database record is updated.
     *
     * @param username the username of the customer being updated
     * @param customer the updated customer information
     * @return the updated customer
     */
    @PutMapping("/users/{username}")
    public Customer update(
            @PathVariable String username,
            @Valid @RequestBody Customer customer) {

        // Pass the updated information to the service layer.
        return service.update(username, customer);
    }

    /**
     * Deletes an existing customer from the database.
     *
     * The customer is identified using their username.
     *
     * A successful deletion returns HTTP status
     * 204 No Content.
     *
     * @param username the username of the customer being deleted
     */
    @DeleteMapping("/users/{username}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String username) {

        // Delete the selected customer.
        service.delete(username);
    }

    /**
     * Calculates and returns a summary of customer sales.
     *
     * The summary includes the total number of customers,
     * total gold purchased, total sales value and average
     * gold purchased per customer.
     *
     * The current gold price is calculated using a fixed
     * rate of 0.00000025 per unit of gold.
     *
     * @return a map containing the calculated sales statistics
     */
    @GetMapping("/reports/summary")
    public Map<String, Object> summary() {

        // Retrieve all customer records.
        var users = service.list(null);

        // Calculate the total amount of gold purchased.
        long gold = users.stream()
                .mapToLong(Customer::getGoldPurchaseAmount)
                .sum();

        // Calculate and return the sales summary.
        // Check for an empty customer list to avoid division by zero.
        return Map.of(
                "totalCustomers", users.size(),
                "totalGold", gold,
                "totalSales", gold * 0.00000025,
                "averageGold", users.isEmpty()
                        ? 0
                        : (double) gold / users.size()
        );
    }

    /**
     * Retrieves all customers through a secured REST endpoint.
     *
     * Access to this endpoint requires a valid JWT bearer
     * token, as configured in the application's security class.
     *
     * The SecurityRequirement annotation identifies the
     * authentication requirement within Swagger documentation.
     *
     * @return a list of all customer records
     */
    @GetMapping("/secure/users")
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(
            name = "bearerAuth")
    public List<Customer> secureUsers() {

        // Retrieve all customers after successful authentication.
        return service.list(null);
    }
}