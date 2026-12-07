package pl.training.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

public final class RangeValidator implements ConstraintValidator<Range, Number> {

    private BigDecimal minValue;
    private BigDecimal maxValue;

    @Override
    public void initialize(final Range range) {
        minValue = BigDecimal.valueOf(range.minValue());
        maxValue = BigDecimal.valueOf(range.maxValue());
    }

    @Override
    public boolean isValid(final Number value, final ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        var number = new BigDecimal(value.toString());
        return number.compareTo(minValue) >= 0 && number.compareTo(maxValue) <= 0;
    }

}
