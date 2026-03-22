package com.sunking.payg.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(@NotBlank @Size(max = 120) String firstName,
                                    @NotBlank @Size(max = 120) String lastName,
                                    @NotBlank @Email @Size(max = 255) String email, @Size(max = 64) String phone) {

}
