package ch.bbw.ss.gateway;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Passes server errors raised by the gateway, such as a missing service instance, on with their own status.
 */
@RestControllerAdvice
public class GatewayExceptionHandler {

    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<Void> handleServerError(HttpServerErrorException exception) {
        return ResponseEntity.status(exception.getStatusCode()).build();
    }
}
