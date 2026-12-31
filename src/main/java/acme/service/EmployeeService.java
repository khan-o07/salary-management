package acme.service;

import acme.dto.CreateEmployee;
import acme.dto.EditEmployee;
import acme.repository.SalaryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {
    static final String DEPARTMENTS = "Engineering|Finance|Marketing|Operations|Sales";

    private final SalaryRepository repository;

    EmployeeService(SalaryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void add(CreateEmployee profile) {
        if (repository.exists(profile.id())) throw new RecordConflict();
        repository.insert(profile);
    }

    public void edit(int id, EditEmployee edit) {
        if (!repository.edit(id,edit)) throw new EmployeeMissing();
    }

    public void deactivate(int id) {
        if (!repository.deactivate(id)) throw new EmployeeMissing();
    }
}
