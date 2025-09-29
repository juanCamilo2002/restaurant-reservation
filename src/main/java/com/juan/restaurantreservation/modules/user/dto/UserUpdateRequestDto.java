package com.juan.restaurantreservation.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequestDto {

    @Schema(description = "Full name of the user", example = "John Doe")
    private String name;

    @Schema(description = "Email of user", example = "john.doe@example.com")
    @Email(message = "Must be a valid email address")
    private String email;

    @Schema(description = "Phone number of the user", example = "+573101234567")
    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Must be a valid phone format")
    private String phone;

    @Schema(description = "Password of the user (optional)", example = "StrongPassword")
    @Size(min = 6, message = "Password must have at least 6 characters")
    private String password;

    @Schema(description = "Role assigned to the user", example = "CUSTOMER")
    private String role;

}
