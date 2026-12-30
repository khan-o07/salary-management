package acme;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
class ApiErrors extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String detail = switch (status.value()) {
            case 409 -> "Record changed. Reopen and review the latest version.";
            case 404 -> "Employee not found.";
            case 400 -> "Check the supplied fields and values.";
            default -> "Request could not be completed.";
        };
        return new ResponseEntity<>(ProblemDetail.forStatusAndDetail(status,detail),headers,status);
    }
}
