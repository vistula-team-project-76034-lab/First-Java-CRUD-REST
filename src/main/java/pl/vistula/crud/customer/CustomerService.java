package pl.vistula.crud.customer;

import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Business logic for customers. The controller (REST API) and the web page both use the same data
 * through this service and the repository.
 */
@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    /** All customers, or only those whose first or last name contains {@code name} (case-insensitive). */
    public List<Customer> findAll(String name) {
        if (name == null || name.isBlank()) {
            return repository.findAllByOrderByIdAsc();
        }
        String term = name.trim();
        return repository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(term, term);
    }

    public Customer findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    public Customer create(Customer customer) {
        customer.setId(null); // the database generates the ID
        return repository.save(customer);
    }

    public Customer update(Long id, Customer data) {
        Customer existing = findById(id); // 404 if it does not exist
        existing.setFirstName(data.getFirstName());
        existing.setLastName(data.getLastName());
        existing.setEmail(data.getEmail());
        return repository.save(existing);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CustomerNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public long count() {
        return repository.count();
    }
}
