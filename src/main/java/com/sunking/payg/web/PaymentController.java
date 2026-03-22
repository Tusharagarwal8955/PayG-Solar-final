package com.sunking.payg.web;

import com.sunking.payg.dto.request.CreatePaymentRequest;
import com.sunking.payg.dto.response.PageResponse;
import com.sunking.payg.dto.response.PaymentResponse;
import com.sunking.payg.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@Tag(name = "Payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a payment (calls mock mobile-money gateway)")
    public PaymentResponse create(@Valid @RequestBody CreatePaymentRequest request) {

        return paymentService.recordPayment(request);
    }

    @GetMapping("/{customerId}")
    @Operation(
            summary = "Payment history for a customer",
            description = """
                    **Query parameters** (see also README → Pagination & sorting):

                    | Param | Meaning |
                    |-------|---------|
                    | `page` | 0-based page index |
                    | `size` | Page size (default **20**) |
                    | `sort` | `property,direction` — use **JPA property names** (`paidAt`, `amount`, `id`, `status`, `createdAt`, …). Repeat `sort` for multi-field sort. |

                    **Defaults:** `sort=paidAt,desc` if you omit `sort`.

                    **Examples:** `?sort=paidAt,asc`, `?sort=amount,desc`, `?sort=amount,desc&sort=id,asc`
                    """)
    public PageResponse<PaymentResponse> listForCustomer(
            @PathVariable Long customerId,
            @ParameterObject
            @PageableDefault(size = 20, sort = "paidAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        return paymentService.listForCustomer(customerId, pageable);
    }

}
