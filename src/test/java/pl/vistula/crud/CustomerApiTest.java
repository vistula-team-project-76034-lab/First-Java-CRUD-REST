package pl.vistula.crud;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.vistula.crud.customer.Customer;
import pl.vistula.crud.customer.CustomerRepository;

/** Integration tests for the REST API. Uses an in-memory database, so the real data file is not touched. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CustomerApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CustomerRepository repository;

    private Long johnId;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        johnId = repository.save(new Customer("John", "Smith", "john@example.com")).getId();
        repository.save(new Customer("Anna", "Kowalska", "anna@example.com"));
    }

    @Test
    void getAllReturns200AndList() throws Exception {
        mvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getByIdReturns200() throws Exception {
        mvc.perform(get("/api/customers/" + johnId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        mvc.perform(get("/api/customers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void postReturns201WithLocation() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Piotr\",\"lastName\":\"Nowak\",\"email\":\"piotr@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void postReturns400WhenInvalid() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"Nowak\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasSize(2)));
    }

    @Test
    void putReturns200() throws Exception {
        mvc.perform(put("/api/customers/" + johnId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"John\",\"lastName\":\"Brown\",\"email\":\"john.brown@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Brown"));
    }

    @Test
    void putReturns404WhenMissing() throws Exception {
        mvc.perform(put("/api/customers/999999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"email\":\"a@b.com\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204ThenGetReturns404() throws Exception {
        mvc.perform(delete("/api/customers/" + johnId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/customers/" + johnId)).andExpect(status().isNotFound());
    }

    @Test
    void filterByName() throws Exception {
        mvc.perform(get("/api/customers").param("name", "john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("John"));
    }

    @Test
    void infoEndpoint() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("76034"))
                .andExpect(jsonPath("$.applicationName").value("First Java CRUD REST"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }
}
