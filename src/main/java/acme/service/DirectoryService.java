package acme.service;

import acme.dto.DirectoryResult;
import acme.repository.SalaryRepository;

import org.springframework.transaction.annotation.*;

@org.springframework.stereotype.Service
public class DirectoryService {
    private final SalaryRepository repository;

    DirectoryService(SalaryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public DirectoryResult search(String q, String country, String department, int page) {
        return repository.search(q.strip(), country, department, page);
    }
}
