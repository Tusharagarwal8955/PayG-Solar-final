package com.sunking.payg.web;

import com.sunking.payg.dto.request.CreateCustomerRequest;
import com.sunking.payg.dto.response.CustomerResponse;
import com.sunking.payg.dto.response.PageResponse;
import com.sunking.payg.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
@Tag(name = "Customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {

        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a customer")
    public CustomerResponse create(@Valid @RequestBody CreateCustomerRequest request) {

        return customerService.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by id")
    public CustomerResponse getById(@PathVariable Long id) {

        return customerService.getById(id);
    }

    @GetMapping
    @Operation(
            summary = "List customers (paginated)",
            description = """
                    **Query:** `page`, `size`, `sort` (same conventions as Payments).

                    **Default:** `sort=id,asc`, `size=20`.

                    **Sortable properties (examples):** `id`, `firstName`, `lastName`, `email`, `createdAt`.
                    """)
    public PageResponse<CustomerResponse> list(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return customerService.list(pageable);
    }

}
