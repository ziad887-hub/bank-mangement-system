package bank;

import java.time.LocalDate;
import java.time.Period;

public class Customer {
    private static int customerCounter = 1000;
    private final int customerId;
    private String fullName;
    private String address;
    private String phoneNumber;
    private String email;
    private final LocalDate dateOfBirth;

    public Customer(String fullName, String address, String phoneNumber, String email, LocalDate dateOfBirth) {
        this.customerId = customerCounter++;
        this.fullName = fullName;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
    }

    public int getCustomerId() { return customerId; }
    public String getFullName() { return fullName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public int getAge() { return Period.between(dateOfBirth, LocalDate.now()).getYears(); }

    @Override
    public String toString() {
        return "ID: " + customerId + ", Name: " + fullName + ", Age: " + getAge() + ", Phone: " + phoneNumber + ", Email: " + email;
    }
}