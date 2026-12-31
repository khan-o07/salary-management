package acme.service;

import acme.dto.SalaryChange;
import acme.dto.SalaryEntry;
import acme.repository.SalaryRepository;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
public class RevisionService {
    private final SalaryRepository repository;

    RevisionService(SalaryRepository repository) {
        this.repository = repository;
    }

    public List<SalaryEntry> history(int id) {
        var entries = repository.history(id);
        if (entries.isEmpty()) throw new EmployeeMissing();
        return entries;
    }

    @Transactional
    public void change(int id, SalaryChange change) {
        if (!repository.advance(id, change.version())) throw new RecordConflict();
        repository.append(id, change.version() + 1, change.amount(), change.reason().strip());
    }
}
