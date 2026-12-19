package com.loganathan.techstore.customer.service;

import com.loganathan.techstore.customer.api.dto.CustomerDtos.CreateCustomerRequest;
import com.loganathan.techstore.customer.api.dto.CustomerDtos.CustomerResponse;
import com.loganathan.techstore.customer.api.dto.CustomerDtos.PageResponse;
import com.loganathan.techstore.customer.domain.Address;
import com.loganathan.techstore.customer.domain.Customer;
import com.loganathan.techstore.customer.repository.CustomerRepository;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        String email = request.email().trim().toLowerCase();
        if (customers.existsByEmailIgnoreCase(email)) {
            throw new CustomerExceptions.ConflictException("Customer email already exists: " + email);
        }
        Customer customer = new Customer(request.externalAuthId(), request.firstName().trim(),
                request.lastName().trim(), email, request.phone());
        if (request.address() != null) {
            var a = request.address();
            customer.addAddress(new Address(a.label(), a.line1(), a.line2(), a.city(), a.state(),
                    a.postalCode(), a.countryCode(), a.defaultAddress()));
        }
        return CustomerResponse.from(customers.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(UUID id) {
        return customers.findById(id).map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerExceptions.NotFoundException("Customer not found: " + id));
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> list(Pageable pageable) {
        Page<Customer> page = customers.findAll(pageable);
        return new PageResponse<>(page.getContent().stream().map(CustomerResponse::from).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
