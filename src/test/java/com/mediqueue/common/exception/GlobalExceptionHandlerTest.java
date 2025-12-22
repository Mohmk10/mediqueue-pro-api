package com.mediqueue.common.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.mediqueue.common.dto.ApiError;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private WebRequest webRequest;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        when(webRequest.getDescription(false)).thenReturn("uri=/test/path");
    }

    @Nested
    @DisplayName("handleBusinessException")
    class HandleBusinessExceptionTests {

        @Test
        @DisplayName("should handle ResourceNotFoundException")
        void shouldHandleResourceNotFoundException() {
            ResourceNotFoundException ex = new ResourceNotFoundException(ErrorCode.PATIENT_NOT_FOUND);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleBusinessException(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getCode()).isEqualTo(ErrorCode.PATIENT_NOT_FOUND.getCode());
        }

        @Test
        @DisplayName("should handle DuplicateResourceException")
        void shouldHandleDuplicateResourceException() {
            DuplicateResourceException ex = new DuplicateResourceException(ErrorCode.PATIENT_PROFILE_EXISTS);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleBusinessException(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            assertThat(response.getBody()).isNotNull();
        }

        @Test
        @DisplayName("should handle generic BusinessException")
        void shouldHandleGenericBusinessException() {
            BusinessException ex = new BusinessException(ErrorCode.BAD_REQUEST);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleBusinessException(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("handleValidationException")
    class HandleValidationExceptionTests {

        @Test
        @DisplayName("should handle ValidationException with field errors")
        void shouldHandleValidationExceptionWithFieldErrors() {
            Map<String, String> errors = new HashMap<>();
            errors.put("email", "Format invalide");
            errors.put("password", "Trop court");

            ValidationException ex = new ValidationException(errors);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleValidationException(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getFieldErrors())
                    .anyMatch(error -> error.getField().equals("email"));
        }
    }

    @Nested
    @DisplayName("handleMethodArgumentNotValid")
    class HandleMethodArgumentNotValidTests {

        @Test
        @DisplayName("should handle MethodArgumentNotValidException")
        void shouldHandleMethodArgumentNotValidException() {
            FieldError fieldError = new FieldError("object", "field", "must not be null");
            when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

            MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleMethodArgumentNotValid(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getFieldErrors())
                    .anyMatch(error -> error.getField().equals("field"));
        }
    }

    @Nested
    @DisplayName("handleConstraintViolation")
    class HandleConstraintViolationTests {

        @Test
        @DisplayName("should handle ConstraintViolationException")
        void shouldHandleConstraintViolationException() {
            @SuppressWarnings("unchecked")
            ConstraintViolation<Object> violation = org.mockito.Mockito.mock(ConstraintViolation.class);
            Path path = org.mockito.Mockito.mock(Path.class);
            
            when(path.toString()).thenReturn("fieldName");
            when(violation.getPropertyPath()).thenReturn(path);
            when(violation.getMessage()).thenReturn("must not be null");

            Set<ConstraintViolation<?>> violations = new HashSet<>();
            violations.add(violation);

            ConstraintViolationException ex = new ConstraintViolationException(violations);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleConstraintViolation(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("handleAccessDenied")
    class HandleAccessDeniedTests {

        @Test
        @DisplayName("should handle AccessDeniedException")
        void shouldHandleAccessDeniedException() {
            AccessDeniedException ex = new AccessDeniedException("Access denied");

            ResponseEntity<ApiError> response = globalExceptionHandler.handleAccessDenied(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getCode()).isEqualTo(ErrorCode.FORBIDDEN.getCode());
        }
    }

    @Nested
    @DisplayName("handleMethodNotSupported")
    class HandleMethodNotSupportedTests {

        @Test
        @DisplayName("should handle HttpRequestMethodNotSupportedException")
        void shouldHandleMethodNotSupportedException() {
            HttpRequestMethodNotSupportedException ex = 
                    new HttpRequestMethodNotSupportedException("DELETE");

            ResponseEntity<ApiError> response = globalExceptionHandler.handleMethodNotSupported(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
            assertThat(response.getBody().getMessage()).contains("DELETE");
        }
    }

    @Nested
    @DisplayName("handleMediaTypeNotSupported")
    class HandleMediaTypeNotSupportedTests {

        @Test
        @DisplayName("should handle HttpMediaTypeNotSupportedException")
        void shouldHandleMediaTypeNotSupportedException() {
            HttpMediaTypeNotSupportedException ex = 
                    new HttpMediaTypeNotSupportedException("text/plain not supported");

            ResponseEntity<ApiError> response = globalExceptionHandler.handleMediaTypeNotSupported(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }
    }

    @Nested
    @DisplayName("handleMissingParam")
    class HandleMissingParamTests {

        @Test
        @DisplayName("should handle MissingServletRequestParameterException")
        void shouldHandleMissingParamException() {
            MissingServletRequestParameterException ex = 
                    new MissingServletRequestParameterException("id", "UUID");

            ResponseEntity<ApiError> response = globalExceptionHandler.handleMissingParam(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().getMessage()).contains("id");
        }
    }

    @Nested
    @DisplayName("handleTypeMismatch")
    class HandleTypeMismatchTests {

        @Test
        @DisplayName("should handle MethodArgumentTypeMismatchException")
        void shouldHandleTypeMismatchException() {
            MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
                    "invalid", UUID.class, "id", null, null);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleTypeMismatch(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody().getMessage()).contains("id");
        }
    }

    @Nested
    @DisplayName("handleNoHandlerFound")
    class HandleNoHandlerFoundTests {

        @Test
        @DisplayName("should handle NoHandlerFoundException")
        void shouldHandleNoHandlerFoundException() {
            NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/unknown", null);

            ResponseEntity<ApiError> response = globalExceptionHandler.handleNoHandlerFound(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody().getMessage()).contains("GET");
        }
    }

    @Nested
    @DisplayName("handleAllUncaughtException")
    class HandleAllUncaughtExceptionTests {

        @Test
        @DisplayName("should handle unexpected exceptions")
        void shouldHandleUnexpectedException() {
            Exception ex = new RuntimeException("Unexpected error");

            ResponseEntity<ApiError> response = globalExceptionHandler.handleAllUncaughtException(ex, webRequest);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
            assertThat(response.getBody()).isNotNull();
        }
    }

}
