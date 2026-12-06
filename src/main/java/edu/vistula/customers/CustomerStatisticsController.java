package edu.vistula.customers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerStatisticsController {
    private final CustomerService service;
    private final String contributorStudentId;

    public CustomerStatisticsController(CustomerService service,
            @Value("${app.contributor-student-id}") String contributorStudentId) {
        this.service = service;
        this.contributorStudentId = contributorStudentId;
    }

    @GetMapping("/api/customers/statistics")
    public CustomerStatistics statistics() {
        return new CustomerStatistics(service.count(), contributorStudentId);
    }

    public record CustomerStatistics(long totalCustomers, String contributorStudentId) {}
}
