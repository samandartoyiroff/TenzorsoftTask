package uz.tuit.tenzorsoft.annotations;


import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;


@Component
public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

    @Override
    public boolean isValid(String email, ConstraintValidatorContext constraintValidatorContext) {
        if (email == null) return false; // or true, depending on whether null is allowed
        return email.matches("^[^@\\s]+@gmail\\.com$");
    }
}
