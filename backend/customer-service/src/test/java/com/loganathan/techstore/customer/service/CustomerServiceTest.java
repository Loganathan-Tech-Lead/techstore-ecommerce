package com.loganathan.techstore.customer.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.loganathan.techstore.customer.api.dto.CustomerDtos.CreateCustomerRequest;
import com.loganathan.techstore.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {
    private final CustomerRepository customers = mock(CustomerRepository.class);
    private final CustomerService service = new CustomerService(customers);

    @Test
    void rejectsDuplicateEmail() {
        CreateCustomerRequest request = new CreateCustomerRequest(
                null, "Demo", "Customer", "DEMO@techstore.example", null, null);
        when(customers.existsByEmailIgnoreCase("demo@techstore.example")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(CustomerExceptions.ConflictException.class)
                .hasMessageContaining("already exists");
    }
}
