package edu.vistula.customers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:statistics-tests;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.contributor-student-id=72930"
})
@AutoConfigureMockMvc
class CustomerStatisticsApiTest {
    @Autowired MockMvc api;
    @Autowired CustomerRepository repository;
    @Autowired ObjectMapper json;

    @BeforeEach void clear() { repository.deleteAll(); }

    @Test void emptyDatabaseReturnsZeroAndTheContributorIdWithoutAuthentication() throws Exception {
        api.perform(get("/api/customers/statistics"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCustomers").value(0))
            .andExpect(jsonPath("$.contributorStudentId").value("72930"));
    }

    @Test void countChangesAfterCreationAndDeletion() throws Exception {
        String response=api.perform(post("/api/customers").contentType("application/json")
            .content("{\"firstName\":\"John\",\"lastName\":\"Smith\",\"email\":\"john@example.com\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=json.readTree(response).get("id").asLong();
        api.perform(get("/api/customers/statistics")).andExpect(jsonPath("$.totalCustomers").value(1));
        api.perform(delete("/api/customers/"+id)).andExpect(status().isNoContent());
        api.perform(get("/api/customers/statistics")).andExpect(jsonPath("$.totalCustomers").value(0));
    }

    @Test void nameFilterDoesNotChangeTheGlobalCount() throws Exception {
        repository.save(new Customer("John","Smith","john@example.com"));
        repository.save(new Customer("Jane","Brown","jane@example.com"));
        api.perform(get("/api/customers").param("name","John"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        api.perform(get("/api/customers/statistics"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalCustomers").value(2));
    }
}
