package edu.vistula.customers;
public class CustomerNotFound extends RuntimeException {
    public CustomerNotFound(long id) { super("Customer " + id + " was not found."); }
}
