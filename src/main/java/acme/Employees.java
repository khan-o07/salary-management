package acme;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
class Employees {
    static final String DEPARTMENTS = "Engineering|Finance|Marketing|Operations|Sales";
    record Profile(@Positive int id, @NotBlank @Size(max=80) String name,
                   @NotNull @Pattern(regexp="Canada|India|United Kingdom|United States") String country,
                   @NotNull @Pattern(regexp=DEPARTMENTS) String department,
                   @NotBlank @Size(max=40) String title,
                   @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount) {}
    record Edit(@NotBlank @Size(max=80) String name,
                @NotNull @Pattern(regexp=DEPARTMENTS) String department,
                @NotBlank @Size(max=40) String title) {}

    private final SalaryRepository repository;

    Employees(SalaryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void add(Profile profile) {
        if (repository.exists(profile.id())) throw new ResponseStatusException(CONFLICT);
        repository.insert(profile);
    }

    void edit(int id, Edit edit) {
        if (!repository.edit(id,edit)) throw new ResponseStatusException(NOT_FOUND);
    }

    void deactivate(int id) {
        if (!repository.deactivate(id)) throw new ResponseStatusException(NOT_FOUND);
    }
}
