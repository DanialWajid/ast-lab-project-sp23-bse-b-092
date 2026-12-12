package shop.support;

import io.cucumber.java.ParameterType;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ParameterTypes {

    @ParameterType("\\$(\\d+(?:\\.\\d{1,2})?)")
    public BigDecimal money(String amount) {
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
    }
}
