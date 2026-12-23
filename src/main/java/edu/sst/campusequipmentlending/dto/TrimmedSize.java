package edu.sst.campusequipmentlending.dto;

import jakarta.validation.*;
import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE_USE, ElementType.FIELD, ElementType.PARAMETER})
@Constraint(validatedBy = TrimmedSize.Check.class)
public @interface TrimmedSize {
    String message() default "must contain {min} to {max} characters after trimming";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    int min() default 1;
    int max() default 40;

    class Check implements ConstraintValidator<TrimmedSize, String> {
        private int min, max;

        public void initialize(TrimmedSize rule) {
            min = rule.min();
            max = rule.max();
        }

        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null) return true; // PATCH can omit a field
            int length = value.strip().length();
            return length >= min && length <= max;
        }
    }
}
