package acme.dto;

import java.math.BigDecimal;

public record CountrySummary(String country,
        int people,
        BigDecimal payroll,
        BigDecimal mean,
        BigDecimal median) {}
