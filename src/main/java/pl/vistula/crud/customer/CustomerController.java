package pl.vistula.crud.customer;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for customers. All responses are JSON.
 *
 * GET    /api/customers            -> 200 list (optional ?name= filter)
 * GET    /api/customers/{id}       -> 200 customer | 404
 * POST   /api/customers            -> 201 created customer + Location header | 400
 * PUT    /api/customers/{id}       -> 200 updated customer | 400 | 404
 * DELETE /api/customers/{id}       -> 204 no content | 404
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public List<Customer> getAll(@RequestParam(required = false) String name) {
        return service.findAll(name); // 200 OK
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable Long id) {
        return service.findById(id); // 200 OK, or 404 via CustomerNotFoundException
    }

    @PostMapping
    public ResponseEntity<Customer> create(@Valid @RequestBody Customer customer) {
        Customer created = service.create(customer);
        URI location = URI.create("/api/customers/" + created.getId());
        return ResponseEntity.created(location).body(created); // 201 Created
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        return service.update(id, customer); // 200 OK
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
