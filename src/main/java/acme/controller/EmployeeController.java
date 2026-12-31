package acme.controller;

import acme.dto.CreateEmployee;
import acme.dto.EditEmployee;
import acme.service.EmployeeService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/employees")
class EmployeeController {
    private final EmployeeService employees;

    EmployeeController(EmployeeService employees) {
        this.employees = employees;
    }

    @PostMapping
    @ResponseStatus(CREATED)
    void add(@Valid @RequestBody CreateEmployee profile) {
        employees.add(profile);
    }

    @PutMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    void edit(@PathVariable int id,@Valid @RequestBody EditEmployee edit) {
        employees.edit(id,edit);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    void deactivate(@PathVariable int id) {
        employees.deactivate(id);
    }
}
