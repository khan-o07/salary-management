package acme.dto;

import java.math.BigDecimal;

public record SalaryBand(String country,
        String department,
        String title,
        BigDecimal minimum,
        BigDecimal maximum,
        BigDecimal median,
        int lowCount,
        int midCount,
        int highCount,
        int floorPay,
        int ceilingPay) {}
