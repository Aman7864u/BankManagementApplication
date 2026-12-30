package com.bank.bankmanagementsystem.service;

import com.bank.bankmanagementsystem.dto.RegisterRequest;
import com.bank.bankmanagementsystem.entity.Customer;
import com.bank.bankmanagementsystem.repository.CustomerRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    private final AccountService accounts;

    public CustomerService(
            AccountService accounts,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    // REGISTER CUSTOMER

    @org.springframework.transaction.annotation.Transactional
    public Customer registerCustomer(
            RegisterRequest request
    ) {

        if (customerRepository.existsByEmail(
                request.getEmail()
        )) {

            throw new RuntimeException(
                    "Email already registered"
            );
        }

        Customer customer = new Customer();

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        // Never store the password as plain text
        customer.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        Customer saved = customerRepository.save(customer);
        accounts.ensureSavingsAccount(saved.getEmail());
        return saved;
    }

    public void ensureCustomerAccount(Customer customer) {
        if (customer.getRole() == com.bank.bankmanagementsystem.enums.Role.CUSTOMER) {
            accounts.ensureSavingsAccount(customer.getEmail());
        }
    }

    // GET CUSTOMER BY ID

    public Customer getCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Customer not found"
                        )
                );
    }

    
    // GET ALL CUSTOMERS

    public List<Customer> getAllCustomers() {

        return customerRepository.findAll();
    }

    // GET CUSTOMER BY EMAIL

    public Customer getCustomerByEmail(String email) {

        return customerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Customer not found"
                        )
                );
    }
}