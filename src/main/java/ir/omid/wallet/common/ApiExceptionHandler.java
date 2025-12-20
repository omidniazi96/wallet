package ir.omid.wallet.common;

import ir.omid.wallet.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex, HttpServletRequest req) {
        LOGGER.warn("Business error {} {}: {}", req.getMethod(), req.getRequestURI(), ex.getMessage());

        ProblemDetail pd = ProblemDetail.forStatus(ex.getHttpStatusCode());
        pd.setTitle("Business rule violated");
        pd.setDetail(ex.getMessage());
        pd.setProperty("code", ex.getClass().getSimpleName());
        return ResponseEntity.status(ex.getHttpStatusCode()).body(pd);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetail> handleMissingHeader(MissingRequestHeaderException ex, HttpServletRequest req) {
        LOGGER.warn("missing required header {} {} {}", ex.getHeaderName(), req.getMethod(), req.getRequestURI());
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Missing Header");
        pd.setDetail("header %s is required".formatted(ex.getHeaderName()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(pd);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpServletRequest req) {
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Validation failed");
        pd.setDetail("Request body validation failed.");
        pd.setProperty("code", "VALIDATION_ERROR");
        pd.setProperty("requestId", MDC.get("requestId"));
        List<Map<String, String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of("field", fe.getField(), "rejectedValue", String.valueOf(fe.getRejectedValue()), "message", fe.getDefaultMessage())).toList();
        pd.setProperty("errors", fieldErrors);
        return ResponseEntity.status(400).body(pd);
    }
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ProblemDetail> handleHandlerMethodValidation(HandlerMethodValidationException ex, HttpServletRequest req) {
        LOGGER.warn("Validation error {} {}: {}", req.getMethod(), req.getRequestURI(), ex.getMessage());

        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setDetail("Request validation failed.");
        pd.setProperty("code", "VALIDATION_ERROR");
        pd.setProperty("requestId", MDC.get("requestId"));

        List<Map<String, String>> errors = ex.getParameterValidationResults().stream()
                .flatMap(pvr -> pvr.getResolvableErrors().stream()
                        .map(err -> Map.of(
                                "parameter", pvr.getMethodParameter().getParameterName() != null ? pvr.getMethodParameter().getParameterName() : "ag".concat(String.valueOf(pvr.getMethodParameter().getParameterIndex())),
                                "message", String.valueOf(err.getDefaultMessage())
                        )))
                .toList();

        pd.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(pd);
    }

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ProblemDetail> handleOptimistic(Exception ex, HttpServletRequest req) {
        LOGGER.warn("Optimistic lock conflict {} {}", req.getMethod(), req.getRequestURI());
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Conflict");
        pd.setDetail("The resource modified concurrently. Retry.");
        pd.setProperty("code", "OPTIMISTIC_LOCK");
        return ResponseEntity.status(409).body(pd);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, HttpServletRequest req) {
        LOGGER.error("Unhandled error {} {}", req.getMethod(), req.getRequestURI(), ex);
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problemDetail.setTitle("Internal error");
        problemDetail.setDetail("Unexpected error occurred.");
        problemDetail.setProperty("code", "INTERNAL_ERROR");
        return ResponseEntity.status(500).body(problemDetail);
    }
}
