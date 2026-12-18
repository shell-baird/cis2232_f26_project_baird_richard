package ca.hccis.osrsapplication.controllers.mvc;

import ca.hccis.osrsapplication.entity.Customer;
import ca.hccis.osrsapplication.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * MVC controller responsible for handling customer management
 * through the OSRS Gold Management website.
 *
 * Provides server-rendered Thymeleaf forms for creating,
 * editing and deleting customer records.
 *
 * CustomerService is used to perform business validation
 * and database operations, keeping business logic separate
 * from the presentation layer.
 *
 * @author RB
 * @date 17/12/2026
 */
@Controller
@RequestMapping("/customers")
public class CustomerMvcController {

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
    public CustomerMvcController(CustomerService service) {
        this.service = service;
    }

    /**
     * Displays an empty customer creation form.
     *
     * A new Customer object is added to the model so that
     * Thymeleaf can bind the form fields to its attributes.
     *
     * @param model the model used to pass data to the view
     * @return the customer-form Thymeleaf template
     */
    @GetMapping("/new")
    public String create(Model model) {

        // Create an empty customer object for the form.
        model.addAttribute("customer", new Customer());

        return "customer-form";
    }

    /**
     * Displays the customer form with existing customer information.
     *
     * The customer is retrieved using their username.
     * The editing attribute identifies that the form is being
     * used to update an existing customer.
     *
     * @param username the username of the customer being edited
     * @param model the model used to pass data to the view
     * @return the customer-form Thymeleaf template
     */
    @GetMapping("/{username}/edit")
    public String edit(@PathVariable String username, Model model) {

        // Retrieve the existing customer information.
        model.addAttribute("customer", service.get(username));

        // Set the form to editing mode.
        model.addAttribute("editing", true);

        return "customer-form";
    }

    /**
     * Processes the submitted customer form.
     *
     * Determines whether a customer is being created or updated
     * using the editing parameter.
     *
     * Entity validation and business validation are performed
     * before customer information is saved to the database.
     *
     * If validation fails, the customer form is displayed again
     * with the appropriate error information.
     *
     * @param customer the customer information submitted by the form
     * @param errors the results of entity and business validation
     * @param editing determines whether an existing customer is being edited
     * @param model the model used to pass data to the view
     * @return the customer form if validation fails, otherwise
     *         a redirect to the customer list
     */
    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute Customer customer,
            BindingResult errors,
            @RequestParam(defaultValue = "false") boolean editing,
            Model model) {

        // Preserve the current form mode.
        model.addAttribute("editing", editing);

        // Return to the form if entity validation fails.
        if (errors.hasErrors()) {
            return "customer-form";
        }

        try {

            // Determine whether to update or create a customer.
            if (editing) {
                service.update(customer.getUserName(), customer);
            } else {
                service.add(customer);
            }

        } catch (ResponseStatusException e) {

            // Add the business validation error to the form.
            errors.reject("business", e.getReason());

            return "customer-form";
        }

        // Return to the customer list after a successful save.
        return "redirect:/customers";
    }

    /**
     * Deletes an existing customer using their username.
     *
     * The customer service handles the retrieval and deletion
     * of the customer record from the database.
     *
     * @param username the username of the customer being deleted
     * @return a redirect to the customer list
     */
    @PostMapping("/{username}/delete")
    public String delete(@PathVariable String username) {

        // Delete the selected customer.
        service.delete(username);

        // Return to the updated customer list.
        return "redirect:/customers";
    }
}