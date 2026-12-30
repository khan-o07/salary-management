package acme;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.*;
import org.springframework.web.bind.annotation.*;

@RestController
class Directory {
    private final JdbcClient db;

    Directory(JdbcClient db) {
        this.db = db;
    }

    record Employee(int id, String name, String country, String department, String title,
                    BigDecimal amount, int version) {}
    record Summary(String country, int people, BigDecimal payroll, BigDecimal mean, BigDecimal median) {}
    record Result(List<Employee> rows, List<Summary> groups) {}

    @GetMapping("/api/token")
    String token(CsrfToken token) {
        return token.getToken();
    }

    private static final String FILTER = """
         FROM employee e JOIN revision r ON e.id=r.employee_id AND e.version=r.version
         WHERE (locate(lower(:q),lower(e.name))>0 OR cast(e.id as varchar)=:q)
           AND (:country='' OR country=:country)
           AND (:dept='' OR department=:dept)
        """;

    @GetMapping("/api/employees")
    @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public Result search(@RequestParam(defaultValue="") @Size(max=80) String q,
                  @RequestParam(defaultValue="") String country,
                  @RequestParam(defaultValue="") String department,
                  @RequestParam(defaultValue="0") @Min(0) @Max(100000) int page) {
        var filters = java.util.Map.of("q",q.strip(),"country",country,"dept",department);
        var rows = db.sql("SELECT e.*, amount " + FILTER + " ORDER BY id LIMIT 25 OFFSET :start")
                .params(filters).param("start",page*25).query(Employee.class).list();
        var groups = db.sql("""
                SELECT country, count(*) AS people, sum(amount) AS payroll,
                       round(avg(amount),2) AS mean, round(median(amount),2) AS median
                """ + FILTER + " GROUP BY country ORDER BY country")
                .params(filters).query(Summary.class).list();
        return new Result(rows, groups);
    }
}
