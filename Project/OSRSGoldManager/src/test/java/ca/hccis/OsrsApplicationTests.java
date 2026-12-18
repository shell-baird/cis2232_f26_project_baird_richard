package ca.hccis;
import ca.hccis.osrsapplication.entity.Customer;
import ca.hccis.osrsapplication.repository.CustomerRepository;
import ca.hccis.osrsapplication.service.CustomerService;
import ca.hccis.osrsapplication.controllers.rest.ReportsController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class OsrsApplicationTests {
    @Test void minimumOrderRejected() {
        Customer c=new Customer(); c.setGoldPurchaseAmount(999L);
        assertThrows(ResponseStatusException.class,()->new CustomerService(mock(CustomerRepository.class)).validateBusiness(c));
    }
    @Test void searchUsesRepository() {
        CustomerRepository repo=mock(CustomerRepository.class);
        new CustomerService(repo).list("Knight");
        verify(repo).findByUserNameContainingIgnoreCaseOrCharacterNameContainingIgnoreCase("Knight","Knight");
    }
    @Test void restGetAll() throws Exception {
        CustomerService service=mock(CustomerService.class); when(service.list(null)).thenReturn(List.of());
        MockMvcBuilders.standaloneSetup(new ReportsController(service)).build().perform(get("/api/users")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }
    @Test void restInvalidPost() throws Exception {
        MockMvcBuilders.standaloneSetup(new ReportsController(mock(CustomerService.class))).build().perform(post("/api/users").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }
}
