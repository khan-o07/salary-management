package acme;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
class SalaryController {
    private final Directory directory;
    private final Revisions revisions;

    SalaryController(Directory directory, Revisions revisions) {
        this.directory = directory;
        this.revisions = revisions;
    }

    @GetMapping("/api/token")
    String token(CsrfToken token) {
        return token.getToken();
    }

    @GetMapping("/api/employees")
    public Directory.Result search(@RequestParam(defaultValue="") @Size(max=80) String q,
                  @RequestParam(defaultValue="") String country,
                  @RequestParam(defaultValue="") String department,
                  @RequestParam(defaultValue="0") @Min(0) @Max(100000) int page) {
        return directory.search(q,country,department,page);
    }

    @GetMapping("/api/employees/{id}/history")
    List<Revisions.Entry> history(@PathVariable int id) {
        return revisions.history(id);
    }

    @PostMapping("/api/employees/{id}/history")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    void change(@PathVariable int id, @Valid @RequestBody Revisions.Change change) {
        revisions.change(id,change);
    }
}
