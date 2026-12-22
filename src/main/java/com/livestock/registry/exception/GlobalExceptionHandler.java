
package com.livestock.registry.exception;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.HttpMediaTypeNotAcceptableException;

import com.livestock.registry.dto.response.ErrorResponse;
import com.livestock.registry.dto.response.ErrorResponse.FieldError;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(
            DuplicateResourceException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(
            BusinessRuleException ex,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY,
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        List<FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldError(
                        error.getField(),
                        error.getDefaultMessage()))
                .toList();

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation failed",
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                fieldErrors
        );

        return new ResponseEntity<>(
                response, headers, HttpStatus.BAD_REQUEST
        );
    }

    // Handle request parameter validation failures

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        if (ex.isForReturnValue()) {
            logger.error("Controller return value validation failed", ex);

            return handleExceptionInternal(
                    ex, null, headers, status, request);
        }

        List<FieldError> fieldErrors = ex
                .getParameterValidationResults()
                .stream()
                .flatMap(result -> {

                    RequestParam annotation = result
                            .getMethodParameter()
                            .getParameterAnnotation(RequestParam.class);

                    String parameterName = result
                            .getMethodParameter()
                            .getParameterName();

                    if (annotation != null) {
                        if (!annotation.name().isBlank()) {
                            parameterName = annotation.name();
                        } else if (!annotation.value().isBlank()) {
                            parameterName = annotation.value();
                        }
                    }

                    final String field = parameterName != null
                            ? parameterName
                            : "parameter";

                    return result.getResolvableErrors()
                            .stream()
                            .map(error -> new FieldError(
                                    field,
                                    error.getDefaultMessage()));
                })
                .toList();

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation failed",
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                fieldErrors
        );

        return new ResponseEntity<>(
                response, headers, HttpStatus.BAD_REQUEST
        );
    }

    // Handle unsupported HTTP methods

    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String message = "HTTP method " + ex.getMethod()
                + " is not supported.";

        String[] supportedMethods = ex.getSupportedMethods();

        if (supportedMethods != null
                && supportedMethods.length > 0) {

            message += " Supported methods: "
                    + String.join(", ",
                            Arrays.stream(supportedMethods)
                                    .sorted()
                                    .toList());
        }

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                HttpStatus.METHOD_NOT_ALLOWED.getReasonPhrase(),
                message,
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                null
        );

        return new ResponseEntity<>(
                response, headers, HttpStatus.METHOD_NOT_ALLOWED
        );
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Invalid JSON or unsupported field value",
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                null
        );

        return new ResponseEntity<>(
                response, headers, HttpStatus.BAD_REQUEST
        );
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            org.springframework.beans.TypeMismatchException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String message = "Invalid parameter value";

        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            message = "Invalid value for parameter: "
                    + mismatch.getName();
        }

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                null
        );

        return new ResponseEntity<>(
                response, headers, HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        logger.warn("Database constraint violation", ex);

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "Request conflicts with a database constraint",
                request.getRequestURI(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request) {

        logger.error("Unexpected application error", ex);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                request.getRequestURI(),
                null
        );
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            List<FieldError> fieldErrors) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                fieldErrors
        );

        return ResponseEntity.status(status).body(response);
    }

 // Handle unsupported response media types

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotAcceptable(
            HttpMediaTypeNotAcceptableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        return new ResponseEntity<>(null, headers, status);
    }
    
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {

        HttpStatus status = HttpStatus.resolve(statusCode.value());

        String error = status != null
                ? status.getReasonPhrase()
                : "HTTP Error";

        String message = error;

        if (ex instanceof ResponseStatusException exception
                && exception.getReason() != null) {

            message = exception.getReason();
        }

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                statusCode.value(),
                error,
                message,
                request.getDescription(false)
                        .replaceFirst("^uri=", ""),
                null
        );

        return new ResponseEntity<>(
                response, headers, statusCode
        );
    }
}
