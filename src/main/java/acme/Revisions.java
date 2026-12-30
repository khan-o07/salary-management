package acme;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/employees/{id}/history")
class Revisions {
    private final JdbcClient db;

    Revisions(JdbcClient db) {
        this.db = db;
    }

    record Change(@Positive int version,
                  @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,
                  @NotBlank @Size(max=200) String reason) {}
    record Entry(int version, BigDecimal amount, OffsetDateTime changedAt, String reason) {}

    @GetMapping
    List<Entry> history(@PathVariable int id) {
        var entries = db.sql("""
                SELECT version, amount, changed_at, reason FROM revision
                WHERE employee_id=? ORDER BY version DESC
                """).param(id).query(Entry.class).list();
        if (entries.isEmpty()) throw new ResponseStatusException(NOT_FOUND);
        return entries;
    }

    @PostMapping
    @Transactional
    @ResponseStatus(NO_CONTENT)
    public void change(@PathVariable int id, @Valid @RequestBody Change change) {
        int updated = db.sql("UPDATE employee SET version=version+1 WHERE id=? AND version=?")
                .params(id, change.version()).update();
        if (updated == 0) throw new ResponseStatusException(CONFLICT);
        db.sql("INSERT INTO revision(employee_id,version,amount,reason) VALUES(?,?,?,?)")
                .params(id, change.version()+1, change.amount(), change.reason().strip()).update();
    }
}
