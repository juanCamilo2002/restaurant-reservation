package com.juan.restaurantreservation.modules.user.service;

import com.juan.restaurantreservation.modules.user.dto.UserCreateRequestDto;
import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.modules.user.dto.UserUpdateRequestDto;
import com.juan.restaurantreservation.modules.user.entity.User;
import com.juan.restaurantreservation.modules.user.mapper.UserMapper;
import com.juan.restaurantreservation.modules.user.repository.UserRepository;
import com.juan.restaurantreservation.shared.exception.BadRequestException;
import com.juan.restaurantreservation.shared.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserSuccessfully() {
        // given
        UserCreateRequestDto request = new UserCreateRequestDto(
                "John Doe", "john@example.com", "+573101234567", "secret123", "CUSTOMER"
        );

        User mockEntity = new User(
                UUID.randomUUID(), "John Doe", "john@gmail.com", "+573101234567",
                "hashedPassword", User.Role.CUSTOMER, LocalDateTime.now(), LocalDateTime.now()
        );

        UserResponseDto mockResponse = new UserResponseDto(
                mockEntity.getId(), mockEntity.getName(),
                mockEntity.getEmail(), mockEntity.getPhone(),
                mockEntity.getRole().name(), mockEntity.getCreatedAt(), mockEntity.getUpdatedAt()
        );

        // mapper behavior
        when(userMapper.toEntity(request)).thenReturn(mockEntity);
        when(userMapper.toDto(mockEntity)).thenReturn(mockResponse);

        // repo behavior
        when(userRepository.save(any(User.class))).thenReturn(mockEntity);

        // when
        UserResponseDto response = userService.createUser(request);

        // then
        assertNotNull(response.getId());
        assertEquals("John Doe", response.getName());
        assertEquals("john@gmail.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());

        verify(userRepository, times(1)).save(any(User.class));
        verify(userMapper, times(1)).toEntity(request);
        verify(userMapper, times(1)).toDto(mockEntity);
    }

    @Test
    void createUserShouldThrowBadRequestWhenEmailAlreadyExists()    {
        UserCreateRequestDto request = new UserCreateRequestDto(
                "John Doe", "john@gmail.com", "+573101234567", "secret123", "CUSTOMER"
        );

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // when & then
        assertThrows(BadRequestException.class, () -> userService.createUser(request));

        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }
    @Test
    void getAllUsersShouldReturnPagedUser() {
        // run
        User user1 = User.builder()
                .id(UUID.randomUUID())
                .name("John Doe")
                .email("john@example.com")
                .phone("+57 3100000000")
                .role(User.Role.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User user2 = User.builder()
                .id(UUID.randomUUID())
                .name("Jane Doe")
                .email("jane@example.com")
                .phone("+57 3111111111")
                .role(User.Role.ADMIN)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        List<User> users = Arrays.asList(user1, user2);
        Page<User> page = new PageImpl<>((users));

        UserResponseDto dto1 = new UserResponseDto(
                user1.getId(), user1.getName(), user1.getEmail(),
                user1.getPhone(), user1.getRole().name(),
                user1.getCreatedAt(), user1.getUpdatedAt()
        );

        UserResponseDto dto2 = new UserResponseDto(
                user2.getId(), user2.getName(), user2.getEmail(),
                user2.getPhone(), user2.getRole().name(),
                user2.getCreatedAt(), user2.getUpdatedAt()
        );

        when(userRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(userMapper.toDto(user1)).thenReturn(dto1);
        when(userMapper.toDto(user2)).thenReturn(dto2);

        // Act
        Page<UserResponseDto> result = userService.getAllUsers(0, 10, "createdAt");

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("John Doe", result.getContent().get(0).getName());
        assertEquals("ADMIN", result.getContent().get(1).getRole());


        verify(userRepository, times(1)).findAll(any(Pageable.class));
        verify(userMapper, times(1)).toDto(user1);
        verify(userMapper, times(1)).toDto(user2);
    }

    @Test
    void getAllUsersShouldReturnEmptyPageWhenNoUsers() {
        // given
        Page<User> emptyPage = Page.empty();

        when(userRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        // when
        Page<UserResponseDto> result = userService.getAllUsers(0, 10, "createdAt");

        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository, times(1)).findAll(any(Pageable.class));
        verify(userMapper, never()).toDto(any(User.class));
    }

    @Test
    void getUserByIdShouldReturnUserResponseDtoWhenUserExists() {
        // given
        UUID userId = UUID.randomUUID();

        User user = User.builder()
                .id(userId)
                .name("John Doe")
                .email("john@example.com")
                .phone("+57 3100000000")
                .role(User.Role.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserResponseDto userResponseDto = new UserResponseDto(
                user.getId(), user.getName(), user.getEmail(),
                user.getPhone(), user.getRole().name(),
                user.getCreatedAt(), user.getUpdatedAt()
        );

        // mocks
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userResponseDto);

        // when
        UserResponseDto result = userService.getUserById(userId);

        //then
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("CUSTOMER", result.getRole());


        verify(userRepository, times(1)).findById(userId);
        verify(userMapper, times(1)).toDto(user);
    }

    @Test
    void getUserByIdShouldThrowExceptionWhenUserDoesNotExist() {
        // given
        UUID userId = UUID.randomUUID();

        // mocks
        when(userRepository.findById(userId)).thenReturn(java.util.Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> userService.getUserById(userId));

        verify(userRepository, times(1)).findById(userId);
        verify(userMapper, never()).toDto(any());
    }

    @Test
    void deleteUserShouldDeleteSuccessfullyWhenUserExists() {
        UUID userId = UUID.randomUUID();

        when(userRepository.existsById(userId)).thenReturn(true);

        userService.deleteUser(userId);

        verify(userRepository, times(1)).existsById(userId);
        verify(userRepository, times(1)).deleteById(userId);
    }

    @Test
    void deleteUserShouldThrowExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> userService.deleteUser(userId));

        verify(userRepository, times(1)).existsById(userId);
        verify(userRepository, never()).deleteById(userId);
    }

    @Test
    void updateUserShouldReturnUpdatedUser(){
        UUID id = UUID.randomUUID();

        User existingUser = User.builder()
                .id(id)
                .name("Old name")
                .email("old@example.com")
                .phone("+573100000000")
                .role(User.Role.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserUpdateRequestDto updateRequest = new UserUpdateRequestDto(
                "New Name",
                "new@example.com",
                "+573111111111",
                null,
                "ADMIN"

        );

        User updatedUser = User.builder()
                .id(id)
                .name(updateRequest.getName())
                .email(updateRequest.getEmail())
                .phone(updateRequest.getPhone())
                .role(User.Role.ADMIN)
                .createdAt(existingUser.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        UserResponseDto updatedDto = new UserResponseDto(
                updatedUser.getId(), updatedUser.getName(), updatedUser.getEmail(),
                updatedUser.getPhone(), updatedUser.getRole().name(),
                updatedUser.getCreatedAt(), updatedUser.getUpdatedAt()
        );

        when(userRepository.findById(id)).thenReturn(java.util.Optional.of(existingUser));
        when(userRepository.existsByEmail(updateRequest.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);
        when(userMapper.toDto(updatedUser)).thenReturn(updatedDto);

        // Act
        UserResponseDto result = userService.updateUser(id, updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("ADMIN", result.getRole());

        verify(userRepository, times(1)).findById(id);
        verify(userRepository, times(1)).existsByEmail(updateRequest.getEmail());
        verify(userRepository,times(1)).save(any(User.class));
        verify(userMapper, times(1)).toDto(updatedUser);

    }

    @Test
    void updateUserShouldThrowNotFoundWhenUserNotExists() {
        UUID userId = UUID.randomUUID();
        UserUpdateRequestDto updateRequest = new UserUpdateRequestDto(
                "New Name",
                "new@example.com",
                "+573101111111",
                null,
                "ADMIN"
        );

        when(userRepository.findById(userId)).thenReturn(java.util.Optional.empty());

        // Act + assert
        assertThrows(EntityNotFoundException.class, () -> userService.updateUser(userId, updateRequest));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserShouldThrowBadRequestWhenEmailAlreadyExists() {
        UUID userId = UUID.randomUUID();
        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setEmail("old@example.com");

        UserUpdateRequestDto updateRequest = new UserUpdateRequestDto(
                "New Name",
                "duplicate@example.com",
                "+573111111111",
                null,
                "ADMIN"
        );

        when(userRepository.findById(userId)).thenReturn(java.util.Optional.of(existingUser));
        when(userRepository.existsByEmail(updateRequest.getEmail())).thenReturn(true);

        // Act + assert
        assertThrows(BadRequestException.class, () -> userService.updateUser(userId, updateRequest));

        verify(userRepository, never()).save(any());
    }
}
