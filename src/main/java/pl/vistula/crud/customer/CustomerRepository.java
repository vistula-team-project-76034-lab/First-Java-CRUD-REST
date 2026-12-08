package pl.vistula.crud.customer;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA generates the implementation automatically.
 * JpaRepository already provides findAll, findById, save, deleteById, existsById, count ...
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Derived query – Spring builds the SQL from the method name:
     * WHERE LOWER(first_name) LIKE %name% OR LOWER(last_name) LIKE %name%
     */
    List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(
            String firstName, String lastName);

    List<Customer> findAllByOrderByIdAsc();
}
