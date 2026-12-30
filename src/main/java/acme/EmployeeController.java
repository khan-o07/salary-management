package acme;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/employees")
class EmployeeController {
    private final Employees employees;

    EmployeeController(Employees employees) {
        this.employees = employees;
    }

    @PostMapping
    @ResponseStatus(CREATED)
    void add(@Valid @RequestBody Employees.Profile profile) {
        employees.add(profile);
    }

    @PutMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    void edit(@PathVariable int id,@Valid @RequestBody Employees.Edit edit) {
        employees.edit(id,edit);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    void deactivate(@PathVariable int id) {
        employees.deactivate(id);
    }
}
