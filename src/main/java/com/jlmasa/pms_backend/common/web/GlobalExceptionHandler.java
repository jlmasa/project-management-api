package com.jlmasa.pms_backend.common.web;

import com.jlmasa.pms_backend.common.ApiError;
import com.jlmasa.pms_backend.common.BusinessException;
import com.jlmasa.pms_backend.task.service.InvalidTaskTransitionException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.time.Clock;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Clock clock;

    public GlobalExceptionHandler(Clock clock){
        this.clock = clock;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex, HttpServletRequest request){
        return respond(ex.getStatus(), ex.getErrorCode(), ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request){
        return respond(HttpStatus.FORBIDDEN, ex.getMessage(), "You do not have permission to do this.", request);
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex, HttpServletRequest request){
        return respond(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Authentication is required or has failed.", request);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request){
        List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map( fe -> Map.of("field", fe.getField(), "message" , safeMessage(fe))).toList();
        return ResponseEntity.badRequest().body(Map.of(
                "timestamp", clock.instant().toString(), "status", 400, "error", "VALIDATION_ERROR",
                "fieldErrors", fieldErrors, "path", request.getRequestURI(),
                "correlationId", String.valueOf(MDC.get("correlationId"))));
    }
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class,
    IllegalArgumentException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest request){
        return respond(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "The request could not be understood.", request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handlePayloadTooLarge (MaxUploadSizeExceededException ex, HttpServletRequest request){
        return respond(HttpStatus.CONTENT_TOO_LARGE, "PAYLOAD_TOO_LARGE", "The upload exceeds the size limit", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest request){
        log.error("Unhandled exception, correlationId={}", MDC.get("correlationId"), ex);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occured. Quote the correlation id to support", request);
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrityViolation(
            org.springframework.dao.DataIntegrityViolationException ex, HttpServletRequest request){
        String constraintName = extractConstraintName(ex);
        String errorCode = CONSTRAINT_TO_CODE.getOrDefault(constraintName, "CONSTRAINT_VIOLATION");
        return respond(HttpStatus.CONFLICT, errorCode, "This request conflicts with existing data.", request);
    }
    @ExceptionHandler({org.springframework.orm.ObjectOptimisticLockingFailureException.class,
    org.springframework.dao.PessimisticLockingFailureException.class,
    org.springframework.dao.QueryTimeoutException.class})
    public ResponseEntity<ApiError> handleLockingConflict(Exception ex, HttpServletRequest request){
        return respond(HttpStatus.CONFLICT, "RETRY_CONFLICT", "This resource is being updated; please retry.", request);
    }

    @ExceptionHandler(InvalidTaskTransitionException.class)
    public ResponseEntity<ApiError> handleInvalidTransition(InvalidTaskTransitionException ex, jakarta.servlet.http.HttpServletRequest request){
        ApiError body = new ApiError(clock.instant(), 409, "INVALID_STATE_TRANSITION", ex.getMessage(), request.getRequestURI(), org.slf4j.MDC.get("correlationId"));
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    @ExceptionHandler(com.jlmasa.pms_backend.assignment.service.InvalidTimerOperationException.class)
    public ResponseEntity<ApiError> handleInvalidTimerOperation(
            com.jlmasa.pms_backend.assignment.service.InvalidTimerOperationException ex,
            jakarta.servlet.http.HttpServletRequest request) {
        ApiError body = new ApiError(clock.instant(), 409, "INVALID_TIMER_OPERATION", ex.getMessage(),
                request.getRequestURI(), org.slf4j.MDC.get("correlationId"));
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    private static final Map<String, String> CONSTRAINT_TO_CODE =  Map.ofEntries(
            Map.entry("uq_work_sessions_one_active_per_assignment", "TIMER_ALREADY_ACTIVE"),
            Map.entry("uq_conversations_task_cycle", "CONVERSATION_CYCLE_EXISTS"),
            Map.entry("uq_users_email", "DUPLICATE_EMAIL"),
            Map.entry("uq_organizations_slug", "DUPLICATE_SLUG"),
            Map.entry("uq_departments_org_code", "DUPLICATE_DEPARTMENT_CODE"),
            Map.entry("uq_projects_org_code", "DUPLICATE_PROJECT_CODE")
    );

    private String extractConstraintName(org.springframework.dao.DataIntegrityViolationException ex) {
        Throwable cause = ex.getMostSpecificCause();
        if (cause instanceof org.postgresql.util.PSQLException psqlEx && psqlEx.getServerErrorMessage() != null) {
            return psqlEx.getServerErrorMessage().getConstraint();
        }
        return null;
    }


    private ResponseEntity<ApiError> respond(HttpStatus status, String errorCode, String message, HttpServletRequest request) {
        ApiError body = new ApiError(clock.instant(), status.value(), errorCode, message,
                request.getRequestURI(), String.valueOf(MDC.get("correlationId")));
        return ResponseEntity.status(status).body(body);
    }
    private static String safeMessage(FieldError fe) {
        return fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "is invalid";
    }
}
