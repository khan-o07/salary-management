package acme.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SalaryEntry(int version,
        BigDecimal amount,
        OffsetDateTime changedAt,
        String reason) {}
