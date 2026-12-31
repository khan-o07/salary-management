package acme.dto;

import java.util.List;

public record ImportReport(int added,
        List<String> errors) {}
