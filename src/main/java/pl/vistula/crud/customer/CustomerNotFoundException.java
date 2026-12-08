package pl.vistula.crud.customer;

/** Thrown when a customer with the given ID does not exist. Converted to 404 Not Found by ApiExceptionHandler. */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long id) {
        super("Customer with id " + id + " not found");
    }
}
