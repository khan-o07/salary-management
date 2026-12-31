package acme.dto;

import java.math.BigDecimal;

public record EmployeeDto(int id,
        String name,
        String country,
        String department,
        String title,
        BigDecimal amount,
        int version) {}
