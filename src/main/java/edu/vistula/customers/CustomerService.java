package edu.vistula.customers;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@Transactional(readOnly=true)
public class CustomerService {
    private final CustomerRepository repository;
    public CustomerService(CustomerRepository repository) { this.repository=repository; }
    public List<Customer> list(String name) {
        String query=name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        // Literal substring semantics: %, _ and apostrophes are ordinary characters.
        return repository.findAll().stream().filter(c ->
            (c.getFirstName()+" "+c.getLastName()).toLowerCase(Locale.ROOT).contains(query)).toList();
    }
    public Customer get(long id) { return repository.findById(id).orElseThrow(() -> new CustomerNotFound(id)); }
    @Transactional public Customer create(CustomerInput input) {
        return repository.save(new Customer(input.firstName(),input.lastName(),input.email()));
    }
    @Transactional public Customer update(long id, CustomerInput input) {
        Customer customer=get(id); customer.update(input.firstName(),input.lastName(),input.email());
        return repository.save(customer);
    }
    @Transactional public void delete(long id) { repository.delete(get(id)); }
    public long count() { return repository.count(); }
}
