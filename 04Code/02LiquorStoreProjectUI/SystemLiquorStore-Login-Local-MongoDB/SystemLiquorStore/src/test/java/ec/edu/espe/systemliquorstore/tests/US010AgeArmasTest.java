package ec.edu.espe.systemliquorstore.tests;

import ec.edu.espe.systemliquorstore.model.Sale;
import ec.edu.espe.systemliquorstore.util.Validation;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

public class US010AgeArmasTest {
    @Test
    public void testAge5() {
        System.out.println("calculateAge5");
        LocalDate birthDate = Validation.parseDate("2000-02-30");
        Sale instance = new Sale(1, LocalDate.parse("2026-10-25"), "OWNER", "CASH");
        boolean expResult = true;
        boolean result = false;
        try {
            instance.calculateAge(birthDate);
        } catch (IllegalArgumentException exception) {
            result = true;
        }
        assertEquals(expResult, result);
        assertFalse(instance.isAgeVerified());
    }

    @Test
    public void testAge6() {
        System.out.println("calculateAge6");
        LocalDate birthDate = Validation.parseDate("2026-10-26");
        Sale instance = new Sale(1, LocalDate.parse("2026-10-25"), "OWNER", "CASH");
        boolean expResult = true;
        boolean result = false;
        try {
            instance.calculateAge(birthDate);
        } catch (IllegalArgumentException exception) {
            result = true;
        }
        assertEquals(expResult, result);
        assertFalse(instance.isAgeVerified());
    }

    @Test
    public void testAge7() {
        System.out.println("calculateAge7");
        LocalDate birthDate = Validation.parseDate("");
        Sale instance = new Sale(1, LocalDate.parse("2026-10-25"), "OWNER", "CASH");
        boolean expResult = true;
        boolean result = false;
        try {
            instance.calculateAge(birthDate);
        } catch (IllegalArgumentException exception) {
            result = true;
        }
        assertEquals(expResult, result);
        assertFalse(instance.isAgeVerified());
    }
}
