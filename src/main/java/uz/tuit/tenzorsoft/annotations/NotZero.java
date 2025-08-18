package uz.tuit.tenzorsoft.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;


@Documented
@Constraint(validatedBy = uz.tuit.tenzorsoft.annotations.NotZeroValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface NotZero {

    String message() default "Value cannot be a 0";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
