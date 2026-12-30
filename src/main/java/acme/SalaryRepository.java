package acme;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import acme.Directory.*;
import acme.Revisions.*;

@org.springframework.stereotype.Repository
class SalaryRepository {
    private final JdbcClient db;

    SalaryRepository(JdbcClient db) {
        this.db = db;
    }

    private static final String FILTER = """
         FROM employee e JOIN revision r ON e.id=r.employee_id AND e.version=r.version
         WHERE (locate(lower(:q),lower(e.name))>0 OR cast(e.id as varchar)=:q)
           AND (:country='' OR country=:country)
           AND (:dept='' OR department=:dept)
        """;

    Result search(String q, String country, String department, int page) {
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

    List<Entry> history(int id) {
        return db.sql("""
                SELECT version, amount, changed_at, reason FROM revision
                WHERE employee_id=? ORDER BY version DESC
                """).param(id).query(Entry.class).list();
    }

    boolean advance(int id, int version) {
        return db.sql("UPDATE employee SET version=version+1 WHERE id=? AND version=?")
                .params(id, version).update() == 1;
    }

    void append(int id, Change change) {
        db.sql("INSERT INTO revision(employee_id,version,amount,reason) VALUES(?,?,?,?)")
                .params(id, change.version()+1, change.amount(), change.reason().strip()).update();
    }
}
