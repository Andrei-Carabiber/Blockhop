package ch.usi.inf.bsc.sa4.blockhop.exception;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.file.AccessDeniedException;
import java.util.NoSuchElementException;

///
/// Tests for the GlobalExceptionHandler class.
///
@SpringBootTest
@DisplayName("In the GlobalExceptionHandler class")
class GlobalExceptionHandlerTest {


    ///
    /// Sample exception message used to check the non-null branch.
    ///
    private static final String SAMPLE_MESSAGE = "something went wrong";

    ///
    /// The handler under test.
    ///
    @Autowired
    private GlobalExceptionHandler handler;

    ///
    /// Test class for handleIllegalArgument (HTTP 400).
    ///
    @Nested
    @DisplayName("handleIllegalArgument")
    class HandleIllegalArgumentTests {

        @Test
        @DisplayName("returns the exception message when it is not null")
        void returnsExceptionMessage() {
            final String result = handler.handleIllegalArgument(new IllegalArgumentException(SAMPLE_MESSAGE));

            Assertions.assertEquals(SAMPLE_MESSAGE, result);
        }

        @Test
        @DisplayName("returns the default message when the exception message is null")
        void returnsDefaultWhenMessageIsNull() {
            final String result = handler.handleIllegalArgument(new IllegalArgumentException());

            Assertions.assertEquals("Bad request", result);
        }
    }

    ///
    /// Test class for handleSecurity (HTTP 403).
    ///
    @Nested
    @DisplayName("handleSecurity")
    class HandleSecurityTests {

        @Test
        @DisplayName("returns the exception message when it is not null")
        void returnsExceptionMessage() {
            final String result = handler.handleSecurity(new SecurityException(SAMPLE_MESSAGE));

            Assertions.assertEquals(SAMPLE_MESSAGE, result);
        }

        @Test
        @DisplayName("returns the default message when the exception message is null")
        void returnsDefaultWhenMessageIsNull() {
            final String result = handler.handleSecurity(new SecurityException());

            Assertions.assertEquals("Forbidden", result);
        }
    }

    ///
    /// Test class for handleAccessDenied (HTTP 403).
    ///
    @Nested
    @DisplayName("handleAccessDenied")
    class HandleAccessDeniedTests {

        @Test
        @DisplayName("returns the exception message when it is not null")
        void returnsExceptionMessage() {
            // AccessDeniedException(String file) exposes the file as the message.
            final String result = handler.handleAccessDenied(new AccessDeniedException(SAMPLE_MESSAGE));

            Assertions.assertEquals(SAMPLE_MESSAGE, result);
        }

        @Test
        @DisplayName("returns the default message when the exception message is null")
        void returnsDefaultWhenMessageIsNull() {
            final String result = handler.handleAccessDenied(new AccessDeniedException(null));

            Assertions.assertEquals("Access denied", result);
        }
    }

    ///
    /// Test class for handleNotFound (HTTP 404).
    ///
    @Nested
    @DisplayName("handleNotFound")
    class HandleNotFoundTests {

        @Test
        @DisplayName("returns the exception message when it is not null")
        void returnsExceptionMessage() {
            final String result = handler.handleNotFound(new NoSuchElementException(SAMPLE_MESSAGE));

            Assertions.assertEquals(SAMPLE_MESSAGE, result);
        }

        @Test
        @DisplayName("returns the default message when the exception message is null")
        void returnsDefaultWhenMessageIsNull() {
            final String result = handler.handleNotFound(new NoSuchElementException());

            Assertions.assertEquals("Resource not found", result);
        }
    }

    ///
    /// Test class for handleIllegalState (HTTP 409).
    ///
    @Nested
    @DisplayName("handleIllegalState")
    class HandleIllegalStateTests {

        @Test
        @DisplayName("returns the exception message when it is not null")
        void returnsExceptionMessage() {
            final String result = handler.handleIllegalState(new IllegalStateException(SAMPLE_MESSAGE));

            Assertions.assertEquals(SAMPLE_MESSAGE, result);
        }

        @Test
        @DisplayName("returns the default message when the exception message is null")
        void returnsDefaultWhenMessageIsNull() {
            final String result = handler.handleIllegalState(new IllegalStateException());

            Assertions.assertEquals("Conflict", result);
        }
    }

    ///
    /// Test class for handleGeneric (HTTP 500 fallback).
    ///
    @Nested
    @DisplayName("handleGeneric")
    class HandleGenericTests {

        @Test
        @DisplayName("returns the fallback message for a generic Exception")
        void returnsFallbackForException() {
            final String result = handler.handleGeneric(new Exception(SAMPLE_MESSAGE));

            Assertions.assertEquals("Unexpected error occurred", result);
        }

        @Test
        @DisplayName("returns the fallback message even for a RuntimeException")
        void returnsFallbackForRuntimeException() {
            final String result = handler.handleGeneric(new RuntimeException());

            Assertions.assertEquals("Unexpected error occurred", result);
        }
    }
}