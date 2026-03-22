package ch.usi.inf.bsc.sa4.blockhop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.NoSuchElementException;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /// 400: Bad request (input invalid)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(IllegalArgumentException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Bad request");
    }

    ///403: Forbidden (not authorized)
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleSecurity(SecurityException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Forbidden");
    }

    /// 403: Forbidden (access denied)
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Access denied");
    }

    /// 404: Not found (resource does not exist)
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoSuchElementException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Resource not found");
    }

    /// 409: Conflict (invalid state e.g. publish not allowed)
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleIllegalState(IllegalStateException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Conflict");
    }

    /// 500: Internal server error (fallback)
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneric(Exception ex) {
        return "Unexpected error occurred";
    }
}