package acme;

import acme.dto.CreateEmployee;
import acme.dto.EditEmployee;
import acme.dto.SalaryChange;
import acme.dto.SalaryEntry;
import acme.service.DirectoryService;
import acme.service.EmployeeService;
import acme.service.RecordConflict;
import acme.service.RevisionService;
import acme.service.SpreadsheetService;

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

    @Autowired DirectoryService directory;

    @Test void paginationDoesNotLimitTotals() {
        var result = directory.search("", "India", "Sales", 1);
        assertThat(result.rows()).hasSize(25);
        assertThat(result.groups().getFirst().people()).isEqualTo(500);
        assertThat(directory.search("10000","","",0).rows()).hasSize(1);
    }

    @Test void evenMedianAndMeanUseCurrentPay() {
        db.update("update employee set department='Pair' where id in (1,5)");
        db.update("update revision set amount=employee_id*100 where employee_id in (1,5)");
        var group = directory.search("","India","Pair",0).groups().getFirst();
        assertThat(group.median()).isEqualByComparingTo("300");
        assertThat(group.mean()).isEqualByComparingTo("300");
        assertThat(group.payroll()).isEqualByComparingTo("600");
    }

    @Autowired RevisionService revisions;

    @Test void staleWriterCannotOverwriteRaise() {
        var raise = new SalaryChange(1,new java.math.BigDecimal("65000.01")," Review ");
        revisions.change(1,raise);
        assertThat(revisions.history(1)).extracting(SalaryEntry::reason)
                .containsExactly("Review","Opening balance");
        assertThat(directory.search("1","","",0).groups().getFirst().payroll())
                .isEqualByComparingTo("65000.01");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> revisions.change(1,raise))
                .isInstanceOf(RecordConflict.class);
    }

    @Autowired EmployeeService employees;

    @Test void archivedProfilesKeepTheirHistory() {
        var profile = new CreateEmployee(10001,"Sam","Canada","Sales","Lead",java.math.BigDecimal.TEN);
        employees.add(profile);
        employees.edit(10001,new EditEmployee("Alex","Finance","Analyst"));
        assertThat(directory.search("10001","","",0).rows().getFirst().name()).isEqualTo("Alex");
        employees.deactivate(10001);
        assertThat(directory.search("10001","","",0).rows()).isEmpty();
        assertThat(revisions.history(10001)).hasSize(1);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> employees.add(profile))
            .isInstanceOf(RecordConflict.class);
    }

    @Autowired SpreadsheetService sheet;

    @Test void invalidBatchDoesNotPartiallyImport() {
        var result=sheet.upload(SpreadsheetService.HEADER+"\n12001,Alex,Canada,Sales,Lead,100\n1,,Canada,Sales,Lead,-1");
        assertThat(result.errors()).hasSize(3).allMatch(e->e.startsWith("Row 3"));
        assertThat(directory.search("12001","","",0).rows()).isEmpty();
    }

    @Test void quotedFieldsAndExportFilters() throws Exception {
        assertThat(sheet.upload(SpreadsheetService.HEADER+"\n12002,\"Smith, Jo\",Canada,Sales,=Formula,12.50").added())
            .isEqualTo(1);
        assertThat(sheet.download("12002","Canada","Sales")).contains("\"Smith, Jo\"","'=Formula","12.50");
        assertThat(sheet.download("","India","Sales").lines().count()).isEqualTo(501);
    }

    @Test void bandsUseLocalBoundariesAndExcludeOtherCountries() {
        db.update("update employee set title='Test' where id in (1,5,9)");
        db.update("update revision set amount=case employee_id when 1 then 800000 when 5 then 900000 else 1500000 end where employee_id in(1,5,9)");
        db.update("update employee set department='Sales' where id in(1,5,9)");
        var result=directory.search("","India","Sales",0);
        var band=result.bands().stream().filter(b->b.title().equals("Test")).findFirst().orElseThrow();
        assertThat(band.minimum()).isEqualByComparingTo("800000");
        assertThat(band.maximum()).isEqualByComparingTo("1500000");
        assertThat(band.median()).isEqualByComparingTo("900000");
        assertThat(java.util.List.of(band.lowCount(),band.midCount(),band.highCount())).containsExactly(1,1,1);
        assertThat(result.bands()).allMatch(b->b.country().equals("India"));
    }
}
