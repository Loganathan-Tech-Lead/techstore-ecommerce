package com.loganathan.techstore.customer.api.dto;

import com.loganathan.techstore.customer.domain.Address;
import com.loganathan.techstore.customer.domain.Customer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class CustomerDtos {
    private CustomerDtos() {
    }

    public record AddressRequest(
            @NotBlank @Size(max = 60) String label,
            @NotBlank @Size(max = 250) String line1,
            @Size(max = 250) String line2,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 100) String state,
            @NotBlank @Size(max = 20) String postalCode,
            @NotBlank @Pattern(regexp = "^[A-Z]{2}$") String countryCode,
            boolean defaultAddress) {
    }

    public record CreateCustomerRequest(
            @Size(max = 100) String externalAuthId,
            @NotBlank @Size(max = 80) String firstName,
            @NotBlank @Size(max = 80) String lastName,
            @NotBlank @Email @Size(max = 180) String email,
            @Size(max = 30) String phone,
            @Valid AddressRequest address) {
    }

    public record AddressResponse(UUID id, String label, String line1, String line2, String city,
                                  String state, String postalCode, String countryCode, boolean defaultAddress) {
        public static AddressResponse from(Address address) {
            return new AddressResponse(address.getId(), address.getLabel(), address.getLine1(), address.getLine2(),
                    address.getCity(), address.getState(), address.getPostalCode(), address.getCountryCode(),
                    address.isDefaultAddress());
        }
    }

    public record CustomerResponse(UUID id, String externalAuthId, String firstName, String lastName,
                                   String email, String phone, String status, List<AddressResponse> addresses,
                                   Instant createdAt, Instant updatedAt) {
        public static CustomerResponse from(Customer customer) {
            return new CustomerResponse(customer.getId(), customer.getExternalAuthId(), customer.getFirstName(),
                    customer.getLastName(), customer.getEmail(), customer.getPhone(), customer.getStatus().name(),
                    customer.getAddresses().stream().map(AddressResponse::from).toList(),
                    customer.getCreatedAt(), customer.getUpdatedAt());
        }
    }

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    }
}
