package acme.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record SalaryChange(@Positive int version,
        @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,
        @NotBlank @Size(max=200) String reason) {}
