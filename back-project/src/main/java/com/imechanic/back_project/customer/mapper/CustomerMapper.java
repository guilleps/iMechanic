package com.imechanic.back_project.customer.mapper;

import com.imechanic.back_project.customer.controller.response.CustomerResponse;
import com.imechanic.back_project.customer.controller.response.CustomerSummaryResponse;
import com.imechanic.back_project.customer.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getFullName(), customer.getDocumentNumber(), customer.getPhone(), customer.getEmail(),
                customer.getUser() == null ? null : customer.getUser().getStatus(),
                !customer.isSelfManaged(), customer.getCreatedAt());
    }

    public CustomerSummaryResponse toSummary(Customer customer) {
        return new CustomerSummaryResponse(customer.getId(), customer.getFullName(), customer.getDocumentNumber(),
                customer.getPhone(), customer.getEmail());
    }
}
