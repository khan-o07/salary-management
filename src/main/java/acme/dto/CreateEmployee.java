package acme.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateEmployee(@Positive int id,
        @NotBlank @Size(max=80) String name,
        @NotNull @Pattern(regexp="Canada|India|United Kingdom|United States") String country,
        @NotNull @Pattern(regexp=DEPARTMENTS) String department,
        @NotBlank @Size(max=40) String title,
        @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount) {
    static final String DEPARTMENTS = "Engineering|Finance|Marketing|Operations|Sales";
}
