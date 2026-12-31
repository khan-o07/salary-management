package acme.service;

import acme.dto.CreateEmployee;
import acme.dto.ImportReport;
import acme.repository.SalaryRepository;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;
import jakarta.validation.Validator;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpreadsheetService {
    public static final String HEADER="id,name,country,department,title,amount";

    private final SalaryRepository repository;
    private final Validator validator;

    SpreadsheetService(SalaryRepository repository, Validator validator) {
        this.repository=repository;
        this.validator=validator;
    }

    @Transactional
    public ImportReport upload(String csv) {
        var pending = new ArrayList<CreateEmployee>();
        var errors = new ArrayList<String>();
        var ids = new HashSet<Integer>();
        var format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).get();
        try (var parser = CSVParser.parse(csv.replaceFirst("^\uFEFF",""),format)) {
            if (!parser.getHeaderNames().equals(List.of(HEADER.split(","))))
                return new ImportReport(0,List.of("Row 1 expected "+HEADER));
            for (CSVRecord row:parser) {
                String prefix="Row "+(row.getRecordNumber()+1)+" — ";
                if(row.getRecordNumber()>10000) return new ImportReport(0,List.of("Limit 10000 rows"));
                if(row.size()!=6) {
                    errors.add(prefix+"expected six columns");
                    continue;
                }
                try {
                    var profile=new CreateEmployee(Integer.parseInt(row.get(0)),row.get(1),
                        row.get(2),row.get(3),row.get(4),new BigDecimal(row.get(5)));
                    for(var violation:validator.validate(profile))
                        errors.add(prefix+violation.getPropertyPath()+" "+violation.getMessage());
                    if(!ids.add(profile.id()) || repository.exists(profile.id()))
                        errors.add(prefix+"duplicate employee ID");
                    pending.add(profile);
                } catch(NumberFormatException invalid) {
                    errors.add(prefix+"invalid ID or amount");
                }
            }
        } catch(IOException | UncheckedIOException | IllegalArgumentException invalid) {
            errors.add("Malformed CSV near row "+(pending.size()+2));
        }
        if(!errors.isEmpty()) return new ImportReport(0,errors);
        if(pending.isEmpty()) return new ImportReport(0,List.of("No employee rows"));
        pending.forEach(repository::insert);
        return new ImportReport(pending.size(),List.of());
    }

    private String safe(String value) {
        return "=+-@".indexOf(value.stripLeading().charAt(0))>=0 ? "'"+value : value;
    }

    public String download(String q,String country,String department) throws IOException {
        var out=new StringWriter();
        try(var printer=new CSVPrinter(out,CSVFormat.DEFAULT)) {
            printer.printRecord((Object[])HEADER.split(","));
            for(var e:repository.exportRows(q,country,department))
                printer.printRecord(e.id(),safe(e.name()),e.country(),e.department(),safe(e.title()),e.amount());
        }
        return out.toString();
    }
}
