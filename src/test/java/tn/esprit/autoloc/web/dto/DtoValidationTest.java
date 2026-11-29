package tn.esprit.autoloc.web.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void agenceRequiresNonBlankNameAndCity() {
        AgenceDto.Request request = new AgenceDto.Request(null, " ", "", null, null);
        Set<ConstraintViolation<AgenceDto.Request>> violations = validator.validate(request);

        assertTrue(violations.stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("nom")));
        assertTrue(violations.stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("ville")));
    }

    @Test
    void clientRequiresValidEmailAndRegistrationDate() {
        ClientDto.Request request = new ClientDto.Request(
                null, "Martin", "Ada", "not-an-email", null, "PERMIS-1", null);
        Set<ConstraintViolation<ClientDto.Request>> violations = validator.validate(request);

        assertTrue(violations.stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("dateInscription")));
    }
}
