/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.NoSuchElementException;
import java.util.Objects;

///
/// Global exception handler that maps application exceptions
/// to HTTP responses.
///
@RestControllerAdvice
public class GlobalExceptionHandler {

    /// 400: Bad request (input invalid)
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgument(final IllegalArgumentException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Bad request");
    }

    /// 403: Forbidden (not authorized)
    @ExceptionHandler(SecurityException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleSecurity(final SecurityException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Forbidden");
    }

    /// 403: Forbidden (access denied)
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(final AccessDeniedException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Access denied");
    }

    /// 404: Not found (resource does not exist)
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(final NoSuchElementException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Resource not found");
    }

    /// 409: Conflict (invalid state)
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleIllegalState(final IllegalStateException ex) {
        return Objects.requireNonNullElse(ex.getMessage(), "Conflict");
    }

    /// 500: Internal server error (fallback)
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneric(final Exception ex) {
        return "Unexpected error occurred";
    }
}