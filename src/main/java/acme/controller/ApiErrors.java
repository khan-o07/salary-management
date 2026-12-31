package acme.controller;

import acme.service.EmployeeMissing;
import acme.service.RecordConflict;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
class ApiErrors extends ResponseEntityExceptionHandler {
    @ExceptionHandler({RecordConflict.class, org.springframework.dao.DuplicateKeyException.class})
    ProblemDetail conflict() {
        return problem(HttpStatus.CONFLICT);
    }

    @ExceptionHandler(EmployeeMissing.class)
    ProblemDetail missing() {
        return problem(HttpStatus.NOT_FOUND);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return new ResponseEntity<>(problem(status), headers, status);
    }

    private ProblemDetail problem(HttpStatusCode status) {
        String detail = switch (status.value()) {
            case 409 -> "Record changed. Reopen and review the latest version.";
            case 404 -> "Employee not found.";
            case 400 -> "Check the supplied fields and values.";
            default -> "Request could not be completed.";
        };
        return ProblemDetail.forStatusAndDetail(status, detail);
    }
}
