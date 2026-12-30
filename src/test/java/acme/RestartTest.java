package acme;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import static org.assertj.core.api.Assertions.assertThat;

class RestartTest {
    @Test void restartPreservesExistingPay(@TempDir Path folder) {
        var source = new DriverManagerDataSource("jdbc:h2:file:" + folder.resolve("salary"),"sa","");
        var init = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"),
                                                 new ClassPathResource("data.sql"));
        init.execute(source);
        var sql = new JdbcTemplate(source);
        sql.update("INSERT INTO revision(employee_id,version,amount,reason) VALUES(1,2,120000,'Review')");
        sql.update("UPDATE employee SET version=2 WHERE id=1");
        init.execute(source);
        assertThat(sql.queryForObject("SELECT count(*) FROM revision",Integer.class)).isEqualTo(10001);
        assertThat(sql.queryForObject("SELECT version FROM employee WHERE id=1",Integer.class)).isEqualTo(2);
    }
}
