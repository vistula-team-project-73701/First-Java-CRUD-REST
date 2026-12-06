package edu.vistula.customers;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:tests;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class CustomerApiTest {
    @Autowired MockMvc api;
    @Autowired CustomerRepository repository;
    @Autowired ObjectMapper json;
    @BeforeEach void clear() { repository.deleteAll(); }
    @Test void completeCustomerLifecycle() throws Exception {
        String body=api.perform(post("/api/customers").contentType("application/json").content("{\"firstName\":\"John\",\"lastName\":\"Smith\",\"email\":\"john@example.com\"}"))
            .andExpect(status().isCreated()).andExpect(header().exists("Location")).andReturn().getResponse().getContentAsString();
        long id=json.readTree(body).get("id").asLong();
        api.perform(get("/api/customers/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("John"));
        api.perform(get("/api/customers").param("name","JOHN")).andExpect(jsonPath("$.length()").value(1));
        api.perform(get("/api/customers").param("name","absent")).andExpect(jsonPath("$.length()").value(0));
        api.perform(put("/api/customers/"+id).contentType("application/json").content("{\"firstName\":\"Jane\",\"lastName\":\"Jones\",\"email\":\"jane@example.com\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.lastName").value("Jones"));
        api.perform(delete("/api/customers/"+id)).andExpect(status().isNoContent()).andExpect(content().string(""));
        api.perform(get("/api/customers/"+id)).andExpect(status().isNotFound());
        api.perform(delete("/api/customers/"+id)).andExpect(status().isNotFound());
    }
    @Test void invalidInputsDoNotChangeData() throws Exception {
        api.perform(post("/api/customers").contentType("application/json").content("{\"firstName\":\" \",\"lastName\":\"X\",\"email\":\"invalid\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.email").exists());
        api.perform(post("/api/customers").contentType("application/json").content("{" )).andExpect(status().isBadRequest());
        api.perform(get("/api/customers/not-a-number")).andExpect(status().isBadRequest());
        api.perform(put("/api/customers/999999").contentType("application/json").content("{\"firstName\":\"John\",\"lastName\":\"Smith\",\"email\":\"john@example.com\"}"))
            .andExpect(status().isNotFound());
        api.perform(get("/api/customers")).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void infoAndWebInterfaceArePublic() throws Exception {
        api.perform(get("/api/info")).andExpect(status().isOk()).andExpect(jsonPath("$.studentId").exists()).andExpect(jsonPath("$.version").value("1.0.0"));
        api.perform(get("/index.html")).andExpect(status().isOk());
    }
}
