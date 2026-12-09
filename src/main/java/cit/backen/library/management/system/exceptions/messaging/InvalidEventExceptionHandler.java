package cit.backen.library.management.system.exceptions.messaging;


import cit.backen.library.management.system.api.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class InvalidEventExceptionHandler {

    @ExceptionHandler(InvalidEventException.class)
    public ResponseEntity<ApiResponse<Object>> handleInvalidEventExceptionHandler(InvalidEventException exception){
        ApiResponse<Object> apiResponse = new ApiResponse<>("BAD_REQUEST", exception.getMessage(), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiResponse);
    }
}
