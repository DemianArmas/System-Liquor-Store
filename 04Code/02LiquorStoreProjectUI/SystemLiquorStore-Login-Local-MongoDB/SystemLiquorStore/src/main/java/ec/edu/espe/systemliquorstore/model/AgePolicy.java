package ec.edu.espe.systemliquorstore.model;

import ec.edu.espe.systemliquorstore.exception.BusinessRuleException;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;

public final class AgePolicy {
    public static final int MINIMUM_AGE = 18;

    private AgePolicy() {
    }

    public static int calculateAge(LocalDate date, LocalDate birthDate) {
        if (!Validation.isValidDate(date)) {
            throw new IllegalArgumentException("Invalid sale date.");
        }
        if (!Validation.isValidDate(birthDate)) {
            throw new IllegalArgumentException("Invalid birth date.");
        }
        if (birthDate.isAfter(date)) {
            throw new IllegalArgumentException("Birth date cannot be after the sale date.");
        }
        int age = date.getYear() - birthDate.getYear();
        if (date.getMonthValue() < birthDate.getMonthValue()
                || (date.getMonthValue() == birthDate.getMonthValue()
                && date.getDayOfMonth() < birthDate.getDayOfMonth())) {
            age--;
        }
        return age;
    }

    public static int requireAdult(LocalDate date, LocalDate birthDate) {
        int age = calculateAge(date, birthDate);
        if (age < MINIMUM_AGE) {
            throw new BusinessRuleException("The customer must be at least " + MINIMUM_AGE + " years old.");
        }
        return age;
    }
}
