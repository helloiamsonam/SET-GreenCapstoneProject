package com.setgreen.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Body of an invitation request. The invited user receives a generated one-time password by email.
 */
@Data
public class SignUpForm {
    @NotEmpty(message = "First Name must not be empty!")
    private String firstname;

    @NotEmpty(message = "Last Name must not be empty!")
    private String lastname;

    @Email(message = "Email must be valid")
    @NotEmpty(message = "Email must not be empty!")
    private String email;

    @NotNull(message = "User must have a role!")
    private Role role;
}
