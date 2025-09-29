package com.juan.restaurantreservation.shared.docs.responses;

import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.shared.response.RestResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "UserResponseWrapper", description = "Wrapper response containing a UserResponseDto")
public class UserResponseWrapper extends RestResponse<UserResponseDto> {
}
