package acme;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.*;
import org.springframework.transaction.annotation.*;

@org.springframework.stereotype.Service
class Directory {
    private final SalaryRepository repository;

    Directory(SalaryRepository repository) {
        this.repository = repository;
    }

    record Employee(int id, String name, String country, String department, String title,
                    BigDecimal amount, int version) {}
    record Summary(String country, int people, BigDecimal payroll, BigDecimal mean, BigDecimal median) {}
    record Band(String country,String department,String title,BigDecimal minimum,
                BigDecimal maximum,BigDecimal median,int lowCount,int midCount,int highCount,
                int floorPay,int ceilingPay) {}
    record Result(List<Employee> rows, List<Summary> groups, List<Band> bands) {}

    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public Result search(String q, String country, String department, int page) {
        return repository.search(q.strip(), country, department, page);
    }
}
