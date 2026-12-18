package ca.hccis.osrsapplication.controllers.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import ca.hccis.osrsapplication.service.CustomerService;

/**
 * MVC controller responsible for website navigation within
 * the OSRS Gold Management application.
 *
 * Routes incoming browser requests to the appropriate
 * Thymeleaf templates.
 *
 * Uses CustomerService to retrieve customer information
 * when displaying or searching existing customer records.
 *
 * @author RB
 * @date 17/12/2026
 */
@Controller
public class HomeController {

    /**
     * Service responsible for retrieving customer information
     * and performing customer-related business operations.
     */
    private final CustomerService service;

    /**
     * Constructor used to inject the customer service.
     *
     * @param service the customer service
     */
    public HomeController(CustomerService service) {
        this.service = service;
    }

    /**
     * Handles requests to the root URL of the application.
     *
     * Redirects the user to the main reporting dashboard.
     *
     * @return a redirect to the OSRS reporting dashboard
     */
    @GetMapping("/")
    public String home() {

        return "redirect:/osrs-reports.html";
    }

    /**
     * Displays the main OSRS Gold Management dashboard.
     *
     * The dashboard provides an overview of customer orders
     * and gold purchase statistics.
     *
     * @return the osrs-reports Thymeleaf template
     */
    @GetMapping("/osrs-reports.html")
    public String dashboard() {

        return "osrs-reports";
    }

    /**
     * Displays the customer creation page.
     *
     * Allows the user to enter information for a new
     * customer and gold purchase.
     *
     * @return the create-customer Thymeleaf template
     */
    @GetMapping("/create-customer.html")
    public String create() {

        return "create-customer";
    }

    /**
     * Displays the customer search page.
     *
     * Allows the user to search for existing customer records.
     *
     * @return the search-customers Thymeleaf template
     */
    @GetMapping("/search-customers.html")
    public String search() {

        return "search-customers";
    }

    /**
     * Displays the OSRS Grand Exchange price lookup page.
     *
     * Allows users to look up item pricing information
     * from the OSRS price data service.
     *
     * @return the osrs-prices Thymeleaf template
     */
    @GetMapping("/osrs-prices.html")
    public String prices() {

        return "osrs-prices";
    }

    /**
     * Displays a list of existing customers.
     *
     * If a search term is provided, the customer service
     * searches for matching usernames or character names.
     *
     * If no search term is provided, all customers are returned.
     *
     * @param search the optional customer search term
     * @param model the model used to pass customer data to the view
     * @return the customers Thymeleaf template
     */
    @GetMapping("/customers")
    public String list(
            @org.springframework.web.bind.annotation.RequestParam(required = false)
            String search, Model model) {

        // Retrieve customer records using the service layer.
        // Add the returned records to the Thymeleaf model.
        model.addAttribute("customers", service.list(search));

        return "customers";
    }

    /**
     * Displays the REST API client page.
     *
     * Provides a browser-based interface for interacting
     * with the application's REST API endpoints.
     *
     * @return the api-client Thymeleaf template
     */
    @GetMapping("/api-client.html")
    public String apiClient() {

        return "api-client";
    }
}