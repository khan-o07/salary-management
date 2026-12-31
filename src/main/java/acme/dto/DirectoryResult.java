package acme.dto;

import java.util.List;

public record DirectoryResult(List<EmployeeDto> rows,
        List<CountrySummary> groups,
        List<SalaryBand> bands) {}
