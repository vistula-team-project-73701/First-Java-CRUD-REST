package edu.vistula.customers;
import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService service;
    public CustomerController(CustomerService service) {
        this.service=service;
    }
    @GetMapping public List<Customer> list(@RequestParam(required=false) String name) { return service.list(name); }
    @GetMapping("/{id}") public Customer get(@PathVariable long id) { return service.get(id); }
    @PostMapping public ResponseEntity<Customer> create(@Valid @RequestBody CustomerInput input) {
        Customer customer=service.create(input);
        return ResponseEntity.created(URI.create("/api/customers/"+customer.getId())).body(customer);
    }
    @PutMapping("/{id}") public Customer update(@PathVariable long id,@Valid @RequestBody CustomerInput input) { return service.update(id,input); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) { service.delete(id); return ResponseEntity.noContent().build(); }
}
