package acme;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:contract","HR_PASSWORD=test"})
@AutoConfigureMockMvc(addFilters=false)
@Transactional
class ApiContractTest {
    @Autowired MockMvc mvc;

    private void problem(RequestBuilder request, int code, String message) throws Exception {
        mvc.perform(request)
            .andExpect(status().is(code))
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(code))
            .andExpect(jsonPath("$.detail").value(message))
            .andExpect(jsonPath("$.title").isNotEmpty())
            .andExpect(jsonPath("$.instance").isNotEmpty());
    }

    @Test void invalidQueriesAndBodiesHaveTheSameShape() throws Exception {
        String invalid = "Check the supplied fields and values.";
        problem(get("/api/employees?page=-1"), 400, invalid);
        problem(post("/api/employees").contentType(MediaType.APPLICATION_JSON).content("{}"), 400, invalid);
        problem(post("/api/employees/1/history").contentType(MediaType.APPLICATION_JSON).content("""
                {"version":1,"amount":"0.001","reason":"Review"}
                """), 400, invalid);
        problem(put("/api/employees/1").contentType(MediaType.APPLICATION_JSON).content("{"), 400, invalid);
    }

    @Test void missingHistoryReturnsNotFound() throws Exception {
        problem(get("/api/employees/999999/history"), 404, "Employee not found.");
    }

    @Test void successfulChangeAndStaleRetryKeepTheirContracts() throws Exception {
        String path = "/api/employees/1/history";
        String json = """
                {"version":1,"amount":"85000.01","reason":" Review "}
                """;
        mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isNoContent());
        problem(post(path).contentType(MediaType.APPLICATION_JSON).content(json),
                409, "Record changed. Reopen and review the latest version.");
        mvc.perform(get(path)).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].version").value(2))
            .andExpect(jsonPath("$[0].reason").value("Review"))
            .andExpect(jsonPath("$[1].version").value(1));
    }
}
