package com.juan.restaurantreservation.modules.user.service;

import com.juan.restaurantreservation.modules.user.dto.UserCreateRequestDto;
import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.modules.user.dto.UserUpdateRequestDto;
import com.juan.restaurantreservation.modules.user.entity.User;
import com.juan.restaurantreservation.modules.user.mapper.UserMapper;
import com.juan.restaurantreservation.modules.user.repository.UserRepository;
import com.juan.restaurantreservation.shared.exception.BadRequestException;
import com.juan.restaurantreservation.shared.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    // create user
    @Transactional
    public UserResponseDto createUser(UserCreateRequestDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("The email already exists");
        }

        User user = userMapper.toEntity(dto);
        user = userRepository.save(user);
        return userMapper.toDto(user);
    }

    // list all users
    public Page<UserResponseDto> getAllUsers(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<User> pageEntity = userRepository.findAll(pageable);
        return pageEntity.map(userMapper::toDto);
    }

    // find user by id
    public UserResponseDto getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + id));
        return userMapper.toDto(user);
    }

    // update user
    @Transactional
    public UserResponseDto updateUser(UUID id, UserUpdateRequestDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User Not found" ));
        // if the email change, validate unique
        if (!user.getEmail().equals(dto.getEmail()) && userRepository.existsByEmail(dto.getEmail())){
            throw new BadRequestException("The email already exists");
        }

        userMapper.updateFromDto(dto, user);
        user = userRepository.save(user);
        return userMapper.toDto(user);
    }

    // delete user
    @Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found");
        }

        userRepository.deleteById(id);
    }
}
