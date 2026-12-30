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
         WHERE e.active AND (locate(lower(:q),lower(e.name))>0 OR cast(e.id as varchar)=:q)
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
        var bands = db.sql("""
                SELECT country,department,title,min(amount) AS minimum,max(amount) AS maximum,
                    round(median(amount),2) AS median,
                    count(case when amount < floor_pay then 1 end) AS low_count,
                    count(case when amount >= floor_pay and amount < ceiling_pay then 1 end) AS mid_count,
                    count(case when amount >= ceiling_pay then 1 end) AS high_count,
                    floor_pay, ceiling_pay
                FROM (SELECT country,department,title,amount,
                  case country when 'India' then 900000 else 60000 end AS floor_pay,
                  case country when 'India' then 1500000 else 100000 end AS ceiling_pay
                """ + FILTER + """
                ) matched GROUP BY country,department,title,floor_pay,ceiling_pay
                ORDER BY country,department,title
                """).params(filters).query(Band.class).list();
        return new Result(rows, groups, bands);
    }

    List<Entry> history(int id) {
        return db.sql("""
                SELECT version, amount, changed_at, reason FROM revision
                WHERE employee_id=? ORDER BY version DESC
                """).param(id).query(Entry.class).list();
    }

    boolean advance(int id, int version) {
        return db.sql("UPDATE employee SET version=version+1 WHERE active AND id=? AND version=?")
                .params(id, version).update() == 1;
    }

    List<Employee> exportRows(String q,String country,String department) {
        return db.sql("SELECT e.*, amount " + FILTER + " ORDER BY id")
            .param("q",q.strip()).param("country",country).param("dept",department)
            .query(Employee.class).list();
    }

    boolean exists(int id) {
        return db.sql("SELECT count(*) FROM employee WHERE id=?").param(id).query(Integer.class).single()>0;
    }

    void insert(Employees.Profile p) {
        db.sql("INSERT INTO employee(id,name,country,department,title) VALUES(?,?,?,?,?)")
            .params(p.id(),p.name().strip(),p.country(),p.department(),p.title().strip()).update();
        append(p.id(),new Change(0,p.amount(),"Opening balance"));
    }

    boolean edit(int id, Employees.Edit edit) {
        return db.sql("UPDATE employee SET name=?, department=?, title=? WHERE active AND id=?")
            .params(edit.name().strip(),edit.department(),edit.title().strip(),id).update()==1;
    }

    boolean deactivate(int id) {
        return db.sql("UPDATE employee SET active=false WHERE id=? AND active").param(id).update()==1;
    }

    void append(int id, Change change) {
        db.sql("INSERT INTO revision(employee_id,version,amount,reason) VALUES(?,?,?,?)")
                .params(id, change.version()+1, change.amount(), change.reason().strip()).update();
    }
}
