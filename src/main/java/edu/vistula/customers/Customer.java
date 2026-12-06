package edu.vistula.customers;
import jakarta.persistence.*;
@Entity
@Table(name="customers")
public class Customer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=100) private String firstName;
    @Column(nullable=false, length=100) private String lastName;
    @Column(nullable=false, length=254) private String email;
    protected Customer() {}
    public Customer(String firstName, String lastName, String email) { update(firstName, lastName, email); }
    public void update(String firstName, String lastName, String email) {
        this.firstName=firstName.trim(); this.lastName=lastName.trim(); this.email=email.trim();
    }
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
}
