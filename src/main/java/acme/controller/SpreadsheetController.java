package acme.controller;

import acme.dto.ImportReport;
import acme.service.SpreadsheetService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/employees/csv")
class SpreadsheetController {
    private final SpreadsheetService sheet;

    SpreadsheetController(SpreadsheetService sheet) {
        this.sheet=sheet;
    }

    @PostMapping
    ImportReport upload(@RequestParam MultipartFile file) throws IOException {
        return sheet.upload(new String(file.getBytes(),StandardCharsets.UTF_8));
    }

    @GetMapping(produces="text/csv;charset=UTF-8")
    ResponseEntity<String> download(@RequestParam(defaultValue="") String q,
            @RequestParam(defaultValue="") String country,
            @RequestParam(defaultValue="") String department) throws IOException {
        return ResponseEntity.ok().header("Content-Disposition","attachment; filename=employees.csv")
            .body(sheet.download(q,country,department));
    }
}
