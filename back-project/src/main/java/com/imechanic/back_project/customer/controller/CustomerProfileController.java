package com.imechanic.back_project.customer.controller;

import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.CurrentUser;
import com.imechanic.back_project.customer.controller.request.CustomerUpdateRequest;
import com.imechanic.back_project.customer.controller.response.CustomerResponse;
import com.imechanic.back_project.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/profile")
@RequiredArgsConstructor
@Tag(name = "Mi perfil (cliente)")
public class CustomerProfileController {

    private final CustomerService customerService;

    @Operation(summary = "Ver mis datos")
    @GetMapping
    public CustomerResponse get(@CurrentUser AuthenticatedUser user) {
        return customerService.getProfile(user.customerId());
    }

    @Operation(summary = "Actualizar mis datos")
    @PutMapping
    public CustomerResponse update(@CurrentUser AuthenticatedUser user,
                                   @Valid @RequestBody CustomerUpdateRequest request) {
        return customerService.updateProfile(user.customerId(), request);
    }
}
