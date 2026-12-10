package com.app.pomodoro.task;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class TaskRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void createAcceptsNameOnly() {
        assertThat(validator.validate(new TaskCreateRequest("Course", null, null, null, null))).isEmpty();
    }

    @Test
    void createAcceptsNameAtMaxLength() {
        assertThat(validator.validate(new TaskCreateRequest("a".repeat(250), null, null, null, null))).isEmpty();
    }

    @Test
    void createRejectsNameAboveMaxLength() {
        assertThat(invalidFields(validator.validate(new TaskCreateRequest("a".repeat(251), null, null, null, null))))
                .containsExactly("name");
    }

    @Test
    void createRejectsBlankName() {
        assertThat(invalidFields(validator.validate(new TaskCreateRequest("   ", null, null, null, null))))
                .containsExactly("name");
    }

    @Test
    void createRejectsNonPositiveTimes() {
        assertThat(invalidFields(validator.validate(new TaskCreateRequest("Course", 0, -1, 0, 0))))
                .containsExactlyInAnyOrder("focusMin", "shortBreakMin", "longBreakMin", "cyclesUntilLongBreak");
    }

    @Test
    void updateRequiresAllTimes() {
        assertThat(invalidFields(validator.validate(new TaskUpdateRequest("Course", null, null, null, null))))
                .containsExactlyInAnyOrder("focusMin", "shortBreakMin", "longBreakMin", "cyclesUntilLongBreak");
    }

    @Test
    void updateRejectsNameAboveMaxLength() {
        assertThat(invalidFields(validator.validate(new TaskUpdateRequest("a".repeat(251), 25, 5, 15, 4))))
                .containsExactly("name");
    }

    private static <T> Set<String> invalidFields(Set<ConstraintViolation<T>> violations) {
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}
