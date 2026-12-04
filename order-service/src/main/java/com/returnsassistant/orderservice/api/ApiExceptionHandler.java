package com.returnsassistant.orderservice.api;

import com.returnsassistant.orderservice.order.OrderNotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Turns errors into ProblemDetail (application/problem+json) responses.
 *
 * <p>400 responses name each bad parameter and the rule it broke, in {@code detail} and in an
 * {@code errors} list, so a caller (such as the AI assistant) can fix its request.
 * They never echo the submitted value, so emails can't leak into responses or logs.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** One invalid parameter: its name and what was wrong, without the submitted value. */
    record ParameterError(String parameter, String message) {
    }

    /** Same response for "no such order" and "wrong email". Logs the order number only, never the email. */
    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail orderNotFound(OrderNotFoundException ex) {
        log.info("Order lookup returned not found: orderNumber={}", ex.getOrderNumber());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "No order with this number was found for this email.");
        problem.setTitle("Order not found");
        return problem;
    }

    /** A parameter broke a validation rule, e.g. size=51 or an invalid email. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ParameterError> errors = ex.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> new ParameterError(parameterName(result), message(error))))
                .toList();
        return badRequest(errors);
    }

    /** A required parameter is missing, e.g. no email. */
    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        return badRequest(List.of(new ParameterError(ex.getParameterName(), "is required")));
    }

    /** A parameter has the wrong type, e.g. size=abc. Spring's default message would echo the value. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String parameter = ex.getPropertyName() != null ? ex.getPropertyName() : "request";
        String expected = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "another type";
        return badRequest(List.of(new ParameterError(parameter, "must be of type " + expected)));
    }

    private static ResponseEntity<Object> badRequest(List<ParameterError> errors) {
        String detail = errors.stream()
                .map(e -> e.parameter() + " " + e.message())
                .collect(Collectors.joining("; ", "Invalid request: ", "."));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
        problem.setTitle("Bad Request");
        problem.setProperty("errors", errors.stream()
                .map(e -> Map.of("parameter", e.parameter(), "message", e.message()))
                .toList());
        return ResponseEntity.badRequest().body(problem);
    }

    /** The name the caller used: the @RequestParam/@PathVariable name if set, otherwise the Java name. */
    private static String parameterName(ParameterValidationResult result) {
        MethodParameter parameter = result.getMethodParameter();
        RequestParam requestParam = parameter.getParameterAnnotation(RequestParam.class);
        if (requestParam != null && !requestParam.name().isEmpty()) {
            return requestParam.name();
        }
        PathVariable pathVariable = parameter.getParameterAnnotation(PathVariable.class);
        if (pathVariable != null && !pathVariable.name().isEmpty()) {
            return pathVariable.name();
        }
        String name = parameter.getParameterName();
        return name != null ? name : "parameter " + parameter.getParameterIndex();
    }

    private static String message(MessageSourceResolvable error) {
        return error.getDefaultMessage() != null ? error.getDefaultMessage() : "is invalid";
    }
}
