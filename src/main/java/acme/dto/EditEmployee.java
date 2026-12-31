package acme.dto;

import jakarta.validation.constraints.*;

public record EditEmployee(@NotBlank @Size(max=80) String name,
        @NotNull @Pattern(regexp=CreateEmployee.DEPARTMENTS) String department,
        @NotBlank @Size(max=40) String title) {}
