package acme;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import jakarta.validation.constraints.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@org.springframework.stereotype.Service
class Revisions {
    private final SalaryRepository repository;

    Revisions(SalaryRepository repository) {
        this.repository = repository;
    }

    record Change(@Positive int version,
                  @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,
                  @NotBlank @Size(max=200) String reason) {}
    record Entry(int version, BigDecimal amount, OffsetDateTime changedAt, String reason) {}

    List<Entry> history(int id) {
        var entries = repository.history(id);
        if (entries.isEmpty()) throw new ResponseStatusException(NOT_FOUND);
        return entries;
    }

    @Transactional
    public void change(int id, Change change) {
        if (!repository.advance(id, change.version())) throw new ResponseStatusException(CONFLICT);
        repository.append(id, change);
    }
}
