package ca.hccis;

import ca.hccis.osrsapplication.entity.Customer;
import ca.hccis.osrsapplication.repository.CustomerRepository;
import ca.hccis.osrsapplication.service.CustomerService;
import ca.hccis.osrsapplication.controllers.rest.ReportsController;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Automated test class for the OSRS Gold Management application.
 *
 * Tests customer business validation, repository interactions
 * and REST API functionality.
 *
 * JUnit is used to execute automated tests, Mockito is used
 * to simulate application dependencies, and MockMvc is used
 * to simulate HTTP requests to the REST controller.
 *
 * These tests can be executed without connecting to the
 * application's MySQL database.
 *
 * @author Richard Baird
 * @version 1.0
 */
class OsrsApplicationTests {

    /**
     * Tests that a gold purchase below the minimum required
     * amount of 1,000 gold is rejected.
     *
     * A customer purchasing 999 gold should cause the
     * business validation method to throw an exception.
     */
    @Test
    void minimumOrderRejected() {

        // Arrange: Create a customer with an invalid purchase amount.
        Customer customer = new Customer();
        customer.setGoldPurchaseAmount(999L);

        CustomerRepository repository = mock(CustomerRepository.class);
        CustomerService service = new CustomerService(repository);

        // Act and Assert: Verify that the invalid order is rejected.
        assertThrows(
                ResponseStatusException.class,
                () -> service.validateBusiness(customer)
        );
    }

    /**
     * Tests that searching for a customer uses the correct
     * custom repository method.
     *
     * Verifies that the search term is passed to both the
     * username and character name search parameters.
     */
    @Test
    void searchUsesRepository() {

        // Arrange: Create a mock repository and customer service.
        CustomerRepository repository = mock(CustomerRepository.class);
        CustomerService service = new CustomerService(repository);

        // Act: Search for customers using a partial name.
        service.list("Knight");

        // Assert: Verify that the correct repository method was called.
        verify(repository)
                .findByUserNameContainingIgnoreCaseOrCharacterNameContainingIgnoreCase(
                        "Knight", "Knight"
                );
    }

    /**
     * Tests the REST endpoint responsible for retrieving
     * all customer records.
     *
     * When no customers exist, the endpoint should return
     * HTTP status 200 OK and an empty JSON array.
     *
     * @throws Exception if the simulated HTTP request fails
     */
    @Test
    void restGetAll() throws Exception {

        // Arrange: Create a mock customer service.
        CustomerService service = mock(CustomerService.class);

        // Configure the service to return an empty customer list.
        when(service.list(null)).thenReturn(List.of());

        // Create a simulated REST controller environment.
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportsController(service))
                .build();

        // Act and Assert: Send a GET request and verify the response.
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    /**
     * Tests that the REST API rejects invalid customer information.
     *
     * An empty JSON object is submitted to the customer
     * creation endpoint.
     *
     * The endpoint should reject the request and return
     * HTTP status 400 Bad Request.
     *
     * @throws Exception if the simulated HTTP request fails
     */
    @Test
    void restInvalidPost() throws Exception {

        // Arrange: Create a mock customer service.
        CustomerService service = mock(CustomerService.class);

        // Create a simulated REST controller environment.
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportsController(service))
                .build();

        // Act and Assert: Submit invalid JSON and verify rejection.
        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
