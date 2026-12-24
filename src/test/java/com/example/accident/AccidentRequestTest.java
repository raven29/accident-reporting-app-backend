package com.example.accident;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AccidentRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    static AccidentRequest valid() {
        AccidentRequest r = new AccidentRequest();
        r.setFirstName("John");
        r.setSurname("Doe");
        r.setAddress("1 High Street");
        r.setPostcode("SW1A 1AA");
        r.setContactNumber("0123456789");
        r.setFillerFirstName("Jane");
        r.setFillerSurname("Roe");
        r.setFillerAddress("2 Low Street");
        r.setFillerPostcode("EC1A 1BB");
        r.setFillerContactNumber("0987654321");
        r.setDate(LocalDate.now().minusDays(1));
        r.setTime(LocalTime.of(10, 30));
        r.setLocation("Office");
        r.setDescription("Slipped on a wet floor");
        r.setTreatmentType("No treatment required");
        r.setSignature("John Doe");
        r.setSignDate(LocalDate.now());
        r.setPersonSignature("John Doe");
        return r;
    }

    private static Set<String> invalidFields(AccidentRequest r) {
        return validator.validate(r).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    @DisplayName("valid request has no violations")
    void validRequest() {
        assertThat(validator.validate(valid())).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"SW1A 1AA", "sw1a1aa", "M1 1AE", "B33 8TH"})
    void acceptsUkPostcodes(String postcode) {
        AccidentRequest r = valid();
        r.setPostcode(postcode);
        assertThat(invalidFields(r)).doesNotContain("postcode");
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "ABCDE", "SW1A", ""})
    void rejectsInvalidPostcodes(String postcode) {
        AccidentRequest r = valid();
        r.setPostcode(postcode);
        assertThat(invalidFields(r)).contains("postcode");
    }

    @Test
    void rejectsUnknownRole() {
        AccidentRequest r = valid();
        r.setAccidentPersonRole("Contractor");
        assertThat(invalidFields(r)).contains("accidentPersonRole");
    }

    @Test
    void rejectsShortDescription() {
        AccidentRequest r = valid();
        r.setDescription("short");
        assertThat(invalidFields(r)).contains("description");
    }

    @Test
    void rejectsFutureDate() {
        AccidentRequest r = valid();
        r.setDate(LocalDate.now().plusDays(1));
        assertThat(invalidFields(r)).contains("date");
    }

    @Test
    void rejectsInvalidTreatmentType() {
        AccidentRequest r = valid();
        r.setTreatmentType("Magic");
        assertThat(invalidFields(r)).contains("treatmentType");
    }

    @Test
    void visitorRequiresVisitPurpose() {
        AccidentRequest r = valid();
        r.setAccidentPersonRole(AccidentRequest.ROLE_VISITOR);
        assertThat(invalidFields(r)).contains("visitPurposeValid");

        r.setVisitPurpose("Meeting");
        assertThat(validator.validate(r)).isEmpty();
    }

    @Test
    void otherTreatmentRequiresActionTaken() {
        AccidentRequest r = valid();
        r.setTreatmentType(AccidentRequest.TREATMENT_OTHER);
        assertThat(invalidFields(r)).contains("actionTakenValid");

        r.setActionTaken("Rested");
        assertThat(validator.validate(r)).isEmpty();
    }

    @Test
    void normalizeClearsInapplicableConditionalFields() {
        AccidentRequest r = valid();
        r.setVisitPurpose("Meeting");
        r.setActionTaken("Rested");

        r.normalize();

        assertThat(r.getVisitPurpose()).isNull();
        assertThat(r.getActionTaken()).isNull();
    }

    @Test
    void normalizeKeepsApplicableConditionalFields() {
        AccidentRequest r = valid();
        r.setAccidentPersonRole(AccidentRequest.ROLE_VISITOR);
        r.setVisitPurpose("Meeting");
        r.setTreatmentType(AccidentRequest.TREATMENT_OTHER);
        r.setActionTaken("Rested");

        r.normalize();

        assertThat(r.getVisitPurpose()).isEqualTo("Meeting");
        assertThat(r.getActionTaken()).isEqualTo("Rested");
    }
}
