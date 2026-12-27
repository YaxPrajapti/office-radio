package com.officeradio.office_radio.exception;

import com.officeradio.office_radio.common.ApiErrorResponse;
import com.officeradio.office_radio.common.SystemConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RoomCreationException.class)
    public ResponseEntity<ApiErrorResponse> handleRoomCreationException(RoomCreationException ex) {
        log.error("Room creation failed", ex);
        ApiErrorResponse error = new ApiErrorResponse(
                SystemConstants.ROOM_CREATION_FAILED_CODE,
                SystemConstants.ROOM_CREATION_FAILED_MESSAGE
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        String message = Optional.ofNullable(
                        ex.getBindingResult().getFieldError()
                )
                .map(FieldError::getDefaultMessage)
                .filter(value -> !value.isBlank())
                .orElse(SystemConstants.METHOD_ARG_INVALID_MESSAGE);

        ApiErrorResponse error = new ApiErrorResponse(
                SystemConstants.METHOD_ARG_INVALID_CODE,
                message
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(HostRemovalException.class)
    public ResponseEntity<ApiErrorResponse> handleHostRemovalException(
            HostRemovalException ex
    ) {
        log.error("Host cannot be removed", ex);
        ApiErrorResponse error = new ApiErrorResponse(
                SystemConstants.HOST_REMOVAL_EXCEPTION_CODE,
                SystemConstants.HOST_REMOVAL_EXCEPTION_MESSAGE
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.error("Resource not found", ex);
        ApiErrorResponse errorResponse = new ApiErrorResponse(
                SystemConstants.RESOURCE_NOT_FOUND_CODE,
                SystemConstants.RESOURCE_NOT_FOUND_MESSAGE
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(RoomJoinException.class)
    public ResponseEntity<ApiErrorResponse> handleRoomJoinException(RoomJoinException ex) {
        log.error("Room join failed", ex);
        ApiErrorResponse errorResponse = new ApiErrorResponse(
                SystemConstants.ROOM_JOIN_FAILED_CODE,
                SystemConstants.ROOM_JOIN_FAILED_MESSAGE
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnauthorizedException(UnauthorizedException ex) {
        ApiErrorResponse errorResponse = new ApiErrorResponse(
                SystemConstants.UNAUTHORIZED_CODE,
                SystemConstants.UNAUTHORIZED_MESSAGE
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
}
