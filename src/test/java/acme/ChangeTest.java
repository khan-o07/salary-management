package acme;

import acme.dto.SalaryChange;

import jakarta.validation.Validation;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.assertThat;

class ChangeTest {
    @ParameterizedTest
    @CsvSource({"1,0.01,Raise,true","0,12,Raise,false","1,-1,Raise,false","1,0,Raise,false",
                "1,2.009,Raise,false","1,1000000000000,Raise,false","1,12,' ',false"})
    void checksBoundaries(int version, BigDecimal amount, String reason, boolean valid) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var request = new SalaryChange(version, amount, reason);
            assertThat(factory.getValidator().validate(request).isEmpty()).isEqualTo(valid);
        }
    }
}
