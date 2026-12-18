package ca.hccis.osrsapplication.graphql;

import ca.hccis.osrsapplication.entity.Customer;
import ca.hccis.osrsapplication.service.CustomerService;
import jakarta.validation.Validator;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.*;
import java.util.List;

/**
 * GraphQL controller responsible for providing customer
 * management functionality through the GraphQL API.
 *
 * Allows users to retrieve existing customer records
 * and create new customers using queries and mutations.
 *
 * CustomerService is used to perform business validation
 * and database operations, ensuring consistent functionality
 * across MVC, REST and GraphQL.
 *
 * Jakarta Validator is used to validate customer attributes
 * before submitting new customers to the service layer.
 *
 * @author RB
 * @date 17/12/2026
 */
@Controller
public class CustomerGraphqlController {

    /**
     * Service responsible for customer management
     * and business validation.
     */
    private final CustomerService service;

    /**
     * Validator used to check customer entity attributes
     * against their defined validation constraints.
     */
    private final Validator validator;

    /**
     * Constructor used to inject the customer service
     * and Jakarta Validator.
     *
     * @param service the customer service
     * @param validator the customer entity validator
     */
    public CustomerGraphqlController(
            CustomerService service,
            Validator validator) {

        this.service = service;
        this.validator = validator;
    }

    /**
     * Retrieves all existing customer records through GraphQL.
     *
     * Passing null to the service list method retrieves
     * all customers without applying a search filter.
     *
     * @return a list of all existing customers
     */
    @QueryMapping
    public List<Customer> customers() {

        // Retrieve all customer records from the service layer.
        return service.list(null);
    }

    /**
     * Creates a new customer through a GraphQL mutation.
     *
     * Converts the supplied CustomerInput record into
     * a Customer entity and validates its attributes.
     *
     * If entity validation is successful, the customer
     * is passed to CustomerService for business validation
     * and database storage.
     *
     * @param input the customer information supplied through GraphQL
     * @return the newly created customer
     * @throws IllegalArgumentException if customer fields are invalid
     * @throws NumberFormatException if the gold purchase amount
     *         cannot be converted into a Long
     */
    @MutationMapping
    public Customer addCustomer(@Argument CustomerInput input) {

        // Create a new customer entity.
        Customer c = new Customer();

        // Transfer the GraphQL input values to the customer entity.
        c.setUserName(input.userName());
        c.setCharacterName(input.characterName());
        c.setUserEmail(input.userEmail());
        c.setUserAddress(input.userAddress());

        // Convert the gold purchase amount from String to Long.
        c.setGoldPurchaseAmount(
                Long.valueOf(input.goldPurchaseAmount()));

        // Validate the customer against its entity constraints.
        if (!validator.validate(c).isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid customer fields");
        }

        // Perform business validation and save the customer.
        return service.add(c);
    }

    /**
     * Record representing customer information submitted
     * through a GraphQL mutation.
     *
     * Separates incoming GraphQL data from the Customer
     * database entity.
     *
     * The gold purchase amount is received as a String
     * to support values larger than the standard GraphQL
     * Int data type allows.
     *
     * @param userName the customer's username
     * @param characterName the customer's OSRS character name
     * @param userEmail the customer's email address
     * @param userAddress the customer's address
     * @param goldPurchaseAmount the amount of gold being purchased
     */
    public record CustomerInput(
            String userName,
            String characterName,
            String userEmail,
            String userAddress,
            String goldPurchaseAmount) {
    }
}