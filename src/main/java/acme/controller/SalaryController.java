package acme.controller;

import acme.dto.DirectoryResult;
import acme.dto.SalaryChange;
import acme.dto.SalaryEntry;
import acme.service.DirectoryService;
import acme.service.RevisionService;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
class SalaryController {
    private final DirectoryService directory;
    private final RevisionService revisions;

    SalaryController(DirectoryService directory, RevisionService revisions) {
        this.directory = directory;
        this.revisions = revisions;
    }

    @GetMapping("/api/token")
    String token(CsrfToken token) {
        return token.getToken();
    }

    @GetMapping("/api/employees")
    public DirectoryResult search(@RequestParam(defaultValue="") @Size(max=80) String q,
                  @RequestParam(defaultValue="") String country,
                  @RequestParam(defaultValue="") String department,
                  @RequestParam(defaultValue="0") @Min(0) @Max(100000) int page) {
        return directory.search(q,country,department,page);
    }

    @GetMapping("/api/employees/{id}/history")
    List<SalaryEntry> history(@PathVariable int id) {
        return revisions.history(id);
    }

    @PostMapping("/api/employees/{id}/history")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    void change(@PathVariable int id, @Valid @RequestBody SalaryChange change) {
        revisions.change(id,change);
    }
}
