package com.juan.restaurantreservation.modules.user.service;


import com.juan.restaurantreservation.modules.user.dto.UserCreateRequestDto;
import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.modules.user.dto.UserUpdateRequestDto;
import com.juan.restaurantreservation.modules.user.entity.User;
import com.juan.restaurantreservation.modules.user.repository.UserRepository;
import com.juan.restaurantreservation.shared.response.PageResponse;
import com.juan.restaurantreservation.shared.response.RestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class UserServiceIntegrationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/users";
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateUserSuccessfully() {
        UserCreateRequestDto request = new UserCreateRequestDto(
                "Juan Camilo", "juan@example.com", "+573134101647",
                "Juan2002.", "CUSTOMER"
        );

        ResponseEntity<RestResponse<UserResponseDto>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.POST,
                new HttpEntity<>(request),
                new ParameterizedTypeReference<RestResponse<UserResponseDto>>() {
                }
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("User created successfully");

        Optional<User> userInDb = userRepository.findByEmail("juan@example.com");
        assertThat(userInDb).isPresent();
        assertThat(userInDb.get().getName()).isEqualTo("Juan Camilo");
    }

    @Test
    void shouldReturnBadRequestWhenEmailAlreadyExists() {
        // start - create user exists in db
        User existingUser = User.builder()
                .name("Juan Camilo")
                .email("juan@example.com")
                .phone("+573134101647")
                .password("Secret123")
                .role(User.Role.CUSTOMER)
                .build();

        userRepository.save(existingUser);

        // try to create another user with the same email
        UserCreateRequestDto request = new UserCreateRequestDto(
                "Other User", "juan@example.com", "+573100000000",
                "Secret123!", "CUSTOMER"
        );

        ResponseEntity<RestResponse<UserResponseDto>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.POST,
                new HttpEntity<>(request),
                new ParameterizedTypeReference<RestResponse<UserResponseDto>>() {
                }
        );

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("The email already exists");


    }

    @Test
    void shouldGetAllUsersSuccessfully() {
        // start - create some users in bd
        User user1 = User.builder()
                .name("Juan Camilo")
                .email("juan@example.com")
                .phone("+573134101647")
                .password("Secret123")
                .role(User.Role.CUSTOMER)
                .build();

        User user2 = User.builder()
                .name("Laura Gómez")
                .email("laura@example.com")
                .phone("+573154000000")
                .password("Secret123")
                .role(User.Role.ADMIN)
                .build();

        userRepository.save(user1);
        userRepository.save(user2);

        String url = baseUrl + "?page=0&size=10&sortBy=createdAt";

        // Act - call to the endpoint GET /api/users
        ResponseEntity<RestResponse<PageResponse<UserResponseDto>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<RestResponse<PageResponse<UserResponseDto>>>() {
                }
        );

        // Assert
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Users retrieved successfully");

        PageResponse<UserResponseDto> page = response.getBody().getData();
        assertThat(page).isNotNull();
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent().size()).isEqualTo(2);

        // Check data integrity
        UserResponseDto firstUser = page.getContent().get(0);
        assertThat(firstUser.getEmail()).isIn("juan@example.com", "laura@example.com");
    }

    @Test
    void shouldReturnUserByIdSuccessfully() {
        // Given - create and save a user
        User savedUser = userRepository.save(
                User.builder()
                        .name("Carlos Lopez")
                        .email("carlos@example.com")
                        .phone("+573009876543")
                        .password("Carlos123!")
                        .role(User.Role.CUSTOMER)
                        .build()
        );

        String url = baseUrl + "/" + savedUser.getId();

        // When
        ResponseEntity<RestResponse<UserResponseDto>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<RestResponse<UserResponseDto>>() {
                }
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("user retrieved successfully");

        UserResponseDto user = response.getBody().getData();
        assertThat(user.getEmail()).isEqualTo("carlos@example.com");
        assertThat(user.getName()).isEqualTo("Carlos Lopez");
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() {
        String nonExistentId = "00000000-0000-0000-0000-000000000000";
        String url = baseUrl + "/" + nonExistentId;

        ResponseEntity<RestResponse<Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<RestResponse<Object>>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("User not found with ID: " + nonExistentId);

    }

    @Test
    void shouldUpdateUserSuccessfully() {
        // Given - existing user in DB
        User existingUser = userRepository.save(
                User.builder()
                        .name("Laura Gómez")
                        .email("laura@example.com")
                        .phone("+573001112233")
                        .password("Secret123!")
                        .role(User.Role.CUSTOMER)
                        .build()
        );

        // Update data
        UserUpdateRequestDto updateRequest = new UserUpdateRequestDto(
                "Laura G. Actualizada",
                null, // mismo correo
                "+573009998877",
                "NewPass2025!",
                null
        );

        String url = baseUrl + "/" + existingUser.getId();

        // When
        ResponseEntity<RestResponse<UserResponseDto>> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                new ParameterizedTypeReference<RestResponse<UserResponseDto>>() {}
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("user updated successfully");

        // Verify DB changes
        Optional<User> updatedUser = userRepository.findById(existingUser.getId());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getName()).isEqualTo("Laura G. Actualizada");
        assertThat(updatedUser.get().getEmail()).isEqualTo("laura@example.com");
        assertThat(updatedUser.get().getPhone()).isEqualTo("+573009998877");
        assertThat(updatedUser.get().getPassword()).isEqualTo("NewPass2025!");
        assertThat(updatedUser.get().getRole()).isEqualTo(User.Role.CUSTOMER);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistingUser() {
        String nonExistentId = "00000000-0000-0000-0000-000000000000";

        UserUpdateRequestDto updateRequest = new UserUpdateRequestDto(
                "Nuevo Nombre",
                "nonexistent@example.com",
                "+573009990000",
                "FakePass123!",
                "CUSTOMER"
        );

        String url = baseUrl + "/" + nonExistentId;

        ResponseEntity<RestResponse<UserResponseDto>> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                new HttpEntity<>(updateRequest),
                new ParameterizedTypeReference<RestResponse<UserResponseDto>>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("User Not found");
    }


    @Test
    void shouldDeleteUserSuccessfully() {
        // Given -  user saved
        User existingUser = userRepository.save(
                User.builder()
                        .name("Carlos Pérez")
                        .email("carlos@example.com")
                        .phone("+573009887766")
                        .password("Secret123!")
                        .role(User.Role.CUSTOMER)
                        .build()
        );

        String url = baseUrl + "/" + existingUser.getId();

        // When
        ResponseEntity<RestResponse<Void>> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                HttpEntity.EMPTY,
                new ParameterizedTypeReference<RestResponse<Void>>() {}
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("User deleted successfully");

        // Verify the user is no longer in the DB
        Optional<User> deletedUser = userRepository.findById(existingUser.getId());
        assertThat(deletedUser).isEmpty();
    }

}
