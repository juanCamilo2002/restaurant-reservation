package com.juan.restaurantreservation.modules.user.service;

import com.juan.restaurantreservation.modules.user.dto.UserRequestDto;
import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.modules.user.entity.User;
import com.juan.restaurantreservation.modules.user.mapper.UserMapper;
import com.juan.restaurantreservation.modules.user.repository.UserRespository;
import com.juan.restaurantreservation.shared.exception.BadRequestException;
import com.juan.restaurantreservation.shared.exception.EntityNotfoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRespository userRespository;
    private final UserMapper userMapper;

    // create user
    @Transactional
    public UserResponseDto cresteUser(UserRequestDto dto) {
        if (userRespository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("El correo ya existe");
        }

        User user = userMapper.toEntity(dto);
        user = userRespository.save(user);
        return userMapper.toDto(user);
    }

    // list all users
    public Page<UserResponseDto> getAllUsers(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<User> pageEntity = userRespository.findAll(pageable);
        return pageEntity.map(userMapper::toDto);
    }

    // find user by id
    public UserResponseDto getUserById(UUID id) {
        User user = userRespository.findById(id)
                .orElseThrow(() -> new EntityNotfoundException("Usuario no encontrado con id: " + id));
        return userMapper.toDto(user);
    }

    // update user
    @Transactional
    public UserResponseDto updateUser(UUID id, UserRequestDto dto) {
        User user = userRespository.findById(id)
                .orElseThrow(() -> new EntityNotfoundException("Usuario no encontrado" ));
        // if the email change, validate unique
        if (!user.getEmail().equals(dto.getEmail()) && userRespository.existsByEmail(dto.getEmail())){
            throw new BadRequestException("El correo ya está registrado por otro usuario");
        }

        userMapper.updateFromDto(dto, user);
        user = userRespository.save(user);
        return userMapper.toDto(user);
    }

    // delete user
    @Transactional
    public void deleteUser(UUID id) {
        if (!userRespository.existsById(id)) {
            throw new EntityNotfoundException("User not found");
        }

        userRespository.deleteById(id);
    }
}
