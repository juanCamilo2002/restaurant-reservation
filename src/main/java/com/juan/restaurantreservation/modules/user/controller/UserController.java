package com.juan.restaurantreservation.modules.user.controller;

import com.juan.restaurantreservation.modules.user.dto.UserCreateRequestDto;
import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.modules.user.dto.UserUpdateRequestDto;
import com.juan.restaurantreservation.modules.user.service.UserService;
import com.juan.restaurantreservation.shared.docs.responses.PageUserResponseWrapper;
import com.juan.restaurantreservation.shared.docs.responses.UserResponseWrapper;
import com.juan.restaurantreservation.shared.response.PageResponse;
import com.juan.restaurantreservation.shared.response.RestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User-related operations")
public class UserController {
    private final UserService userService;

    @Operation(
            summary = "Create a new user",
            description = "Create a user with the information provided"
    )
    @ApiResponse(
            responseCode = "201",
            description = "User created successfully",
            content = @Content(schema = @Schema(implementation = UserResponseWrapper.class))
    )
    @PostMapping
    public ResponseEntity<RestResponse<UserResponseDto>> createUser(@Valid @RequestBody UserCreateRequestDto dto) {
        UserResponseDto newUser = userService.createUser(dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(RestResponse.success(newUser, "User created successfully", HttpStatus.CREATED.value()));
    }

    @Operation(
            summary = "List all users",
            description = "Returns a paginated list of users"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Users retrieved successfully",
            content = @Content(schema = @Schema(implementation = PageUserResponseWrapper.class))
    )
    @GetMapping
    public ResponseEntity<RestResponse<PageResponse<UserResponseDto>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy
    ) {
        Page<UserResponseDto> result = userService.getAllUsers(page, size, sortBy);
        return ResponseEntity.ok(
                RestResponse.success(new PageResponse<>(result), "Users retrieved successfully")
        );
    }

    @Operation(
            summary = "Get user by ID",
            description = "Retrieve details of a user by their UUID"
    )
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(
            responseCode = "200",
            description = "user retrieved successfully",
            content = @Content(schema = @Schema(implementation = UserResponseWrapper.class))
    )
    @GetMapping("/{id}")
    public ResponseEntity<RestResponse<UserResponseDto>> getUserById(@PathVariable UUID id) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(RestResponse.success(user, "user retrieved successfully"));
    }

    @Operation(
            summary = "Update user",
            description = "This endpoint updates a user by ID"
    )
    @PutMapping("/{id}")
    public ResponseEntity<RestResponse<UserResponseDto>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequestDto dto
    ) {
        return ResponseEntity.ok(
                RestResponse.success(userService.updateUser(id, dto), "user updated successfully")
        );
    }

    @Operation(
            summary = "Delete user",
            description = "Deletes a user by ID"
    )
    @ApiResponse(responseCode = "204", description = "User deleted successfully")
    @DeleteMapping("/{id}")
    public ResponseEntity<RestResponse<Void>> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(RestResponse.success(null, "User deleted successfully"));
    }
}
