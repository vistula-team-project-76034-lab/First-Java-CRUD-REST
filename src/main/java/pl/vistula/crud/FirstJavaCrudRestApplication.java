package pl.vistula.crud;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import pl.vistula.crud.customer.Customer;
import pl.vistula.crud.customer.CustomerRepository;

@SpringBootApplication
public class FirstJavaCrudRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(FirstJavaCrudRestApplication.class, args);
    }

    /** Adds a few demo customers the first time the application starts (only if the table is empty). */
    @Bean
    CommandLineRunner seedDemoData(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Customer("John", "Smith", "john.smith@example.com"));
                repository.save(new Customer("Anna", "Kowalska", "anna.kowalska@example.com"));
                repository.save(new Customer("Johnny", "Walker", "johnny.walker@example.com"));
            }
        };
    }
}
