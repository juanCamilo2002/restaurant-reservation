package com.juan.restaurantreservation.modules.user.mapper;

import com.juan.restaurantreservation.modules.user.dto.UserCreateRequestDto;
import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.modules.user.dto.UserUpdateRequestDto;
import com.juan.restaurantreservation.modules.user.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    User toEntity(UserCreateRequestDto dto);


    UserResponseDto toDto(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(UserUpdateRequestDto dto, @MappingTarget User entity);
}
