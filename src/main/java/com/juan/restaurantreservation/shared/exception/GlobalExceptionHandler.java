package com.juan.restaurantreservation.shared.exception;

import com.juan.restaurantreservation.shared.response.RestResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler  {

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<RestResponse<Object>> handleBaseException(BaseException ex) {
        RestResponse<Object> response = RestResponse.error(
                ex.getStatus().value(),
                ex.getMessage(),
                null
        );
        return ResponseEntity.status(ex.getStatus()).body(response);
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RestResponse<Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.toList());

        RestResponse<Object> response = RestResponse.error(
                400,
                "Validation error",
                details
        );
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RestResponse<Object>> handleGeneralException(Exception ex) {
        RestResponse<Object> response = RestResponse.error(
                500,
                ex.getMessage(),
                null
        );
        return ResponseEntity.internalServerError().body(response);
    }

}
