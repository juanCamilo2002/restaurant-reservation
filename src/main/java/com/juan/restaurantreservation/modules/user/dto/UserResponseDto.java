package com.juan.restaurantreservation.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {

    @Schema(description = "User unique identifier", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Full name of user", example = "John Doe")
    private String name;

    @Schema(description = "Email of the user", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Phone number", example = "+57 3101234567")
    private String phone;

    @Schema(description = "Role assigned to the user", example = "CUSTOMER")
    private String role;

    @Schema(description = "Date when the user was created")
    private LocalDateTime createdAt;

    @Schema(description = "Date when the user was last updated")
    private LocalDateTime updatedAt;
}
