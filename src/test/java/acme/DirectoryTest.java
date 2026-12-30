package acme;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:test","HR_PASSWORD=test"})
@Transactional
class DirectoryTest {
    @Autowired JdbcTemplate db;

    @Test void everyEmployeeHasOpeningPay() {
        assertThat(db.queryForObject("""
            SELECT count(*) FROM employee e JOIN revision r
            ON e.id=r.employee_id AND e.version=r.version
            """, Integer.class)).isEqualTo(10000);
    }
}
