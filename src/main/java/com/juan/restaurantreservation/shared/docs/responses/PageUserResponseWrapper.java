package com.juan.restaurantreservation.shared.docs.responses;

import com.juan.restaurantreservation.modules.user.dto.UserResponseDto;
import com.juan.restaurantreservation.shared.response.PageResponse;
import com.juan.restaurantreservation.shared.response.RestResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PageUserResponseWrapper", description = "Wrapper response containing a paginated list of UserResponseDto")
public class PageUserResponseWrapper extends RestResponse<PageResponse<UserResponseDto>> {
}
