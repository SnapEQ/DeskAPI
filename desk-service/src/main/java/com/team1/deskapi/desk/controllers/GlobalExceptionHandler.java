package com.team1.deskapi.desk.controllers;

import com.team1.deskapi.desk.exceptions.ConflictException;
import com.team1.deskapi.desk.exceptions.DuplicateResourceException;
import com.team1.deskapi.desk.exceptions.InvalidRequestException;
import com.team1.deskapi.desk.exceptions.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handlePessimisticLockingFailureException(
            PessimisticLockingFailureException exception,
            WebRequest request
    ) {
        log.warn("Pessimistic locking failure", exception);

        ProblemDetail problem = createProblem(
                HttpStatus.CONFLICT,
                "Data conflict",
                "The resource was modified by another request. Please retry",
                "PESSIMISTIC_LOCKING_FAILURE",
                request
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleObjectOptimisticLockingFailure(
            ObjectOptimisticLockingFailureException exception,
            WebRequest request
    ) {
        log.warn("Optimistic locking failure", exception);

        ProblemDetail problem = createProblem(
                HttpStatus.CONFLICT,
                "Data conflict",
                "The resource was modified by another request. Please retry",
                "OPTIMISTIC_LOCKING_FAILURE",
                request
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException(
            ResourceNotFoundException exception,
            WebRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.NOT_FOUND,
                "Resource not found",
                exception.getMessage(),
                "RESOURCE_NOT_FOUND",
                request
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolationException(
        WebRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.CONFLICT,
                "Data conflict",
                "The request conflicts with existing data",
                "DATA_INTEGRITY_VIOLATION",
                request
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateResourceException(
            DuplicateResourceException exception,
            WebRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.CONFLICT,
                "Duplicate resource",
                exception.getMessage(),
                "DUPLICATE_RESOURCE",
                request
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ProblemDetail> handleInvalidRequestException(
            InvalidRequestException exception,
            WebRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.BAD_REQUEST,
                "Invalid request",
                exception.getMessage(),
                "INVALID_REQUEST",
                request
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetail> handleConflictException(
            ConflictException exception,
            WebRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.CONFLICT,
                "Conflict occurred",
                exception.getMessage(),
                "CONFLICT",
                request
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(
            WebRequest request
    ) {
        ProblemDetail problem = createProblem(
                HttpStatus.FORBIDDEN,
                "Access denied",
                "You do not have permission to access this resource.",
                "ACCESS_DENIED",
                request
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
            Exception exception,
            WebRequest request
    ) {

        log.error("Unhandled exception", exception);

        ProblemDetail problem = createProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                "An unexpected error occurred.",
                "INTERNAL_SERVER_ERROR",
                request
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
       ProblemDetail problem = createProblem(
               status,
               "Validation failed",
               "One or more request fields are invalid.",
               "VALIDATION_FAILED",
               request
       );

       Map<String, List<String>> errors = exception.getFieldErrors()
               .stream()
               .collect(Collectors.groupingBy(
                       FieldError::getField,
                       LinkedHashMap::new,
                       Collectors.mapping(
                               error -> Objects.requireNonNullElse(
                                       error.getDefaultMessage(),
                                       "Invalid value"
                               ),
                               Collectors.toList()
                       )
               ));

       problem.setProperty("errors", errors);

       return handleExceptionInternal(
               exception,
               problem,
               headers,
               status,
               request
       );
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            @NonNull Exception exception,
            @Nullable Object body,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request
    ) {
        ResponseEntity<Object> response = super.handleExceptionInternal(
                exception,
                body,
                headers,
                status,
                request
        );

        if (response == null) {
            return null;
        }

        ProblemDetail problem;

        if (response.getBody() instanceof ProblemDetail existingProblem) {
            problem = existingProblem;
        } else {
            problem = ProblemDetail.forStatusAndDetail(
                    status,
                    status.is5xxServerError()
                    ? "An unexpected error occurred"
                    : "The request could not be processed"
            );
        }

        enrichProblem(problem, status, request);

        return new ResponseEntity<>(
                problem,
                response.getHeaders(),
                response.getStatusCode()
        );
    }


    private ProblemDetail createProblem(
            HttpStatusCode status,
            String title,
            String detail,
            String code,
            WebRequest request
    ) {
        var problem = ProblemDetail.forStatusAndDetail(
                status,
                detail
        );

        problem.setTitle(title);
        problem.setType(problemType(code));
        problem.setProperty("code", code);

        addRequestInformation(problem, request);

        return problem;
    }

    private void addRequestInformation(
            ProblemDetail problem,
            WebRequest request
    ) {
        if(!(request instanceof ServletWebRequest servletWebRequest)) {
            return;
        }

        var servletRequest = servletWebRequest.getRequest();

        if (problem.getInstance() == null) {
            problem.setInstance(
                    URI.create(servletRequest.getRequestURI())
            );
        }

        problem.setProperty(
                "requestId",
                servletRequest.getRequestId()
        );
    }

    private void enrichProblem(
            ProblemDetail problem,
            HttpStatusCode status,
            WebRequest request
    ) {
        Map<String, Object> properties = problem.getProperties();

        String code = properties != null
                && properties.get("code") instanceof String existingCode
                ? existingCode
                : defaultCode(status);

        problem.setProperty("code", code);

        if (problem.getType() == null
                || URI.create("about:blank").equals(problem.getType())) {
            problem.setType(problemType(code));
        }

        if (problem.getTitle() == null) {
            var httpStatus = HttpStatus.resolve(status.value());

            problem.setTitle(
                    httpStatus != null
                    ? httpStatus.getReasonPhrase()
                            : "HTTP error"
            );
        }

        addRequestInformation(problem, request);
    }

    private String defaultCode(HttpStatusCode status) {
        var httpStatus = HttpStatus.resolve(status.value());

        return httpStatus != null
                ? httpStatus.name()
                : "HTTP_" + status.value();
    }

    private URI problemType(String code) {
        return URI.create(
                "/problems/"
                + code.toLowerCase(Locale.ROOT)
                        .replace('_', '-')
        );
    }
}
