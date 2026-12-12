package com.carrental.pricing;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LateReturnFeeCalculatorTest {

    private Rental rental() {
        Customer customer = new Customer("C-1", "Test Customer", "test@example.com", "05550000000");
        Vehicle vehicle = new Vehicle("V-1", "34 TST 001", "Toyota", "Corolla",
                2022, new BigDecimal("1000.00"), true);
        return new Rental("R-1", customer, vehicle,
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 4));
    }

    @Test
    void noFeeWhenReturnedOnTimeOrEarly() {
        LateReturnFeeCalculator calculator = new LateReturnFeeCalculator();
        assertEquals(new BigDecimal("0.00"), calculator.calculate(rental(), LocalDate.of(2027, 1, 4)));
        assertEquals(new BigDecimal("0.00"), calculator.calculate(rental(), LocalDate.of(2027, 1, 3)));
    }

    @Test
    void chargesDefaultMultiplierPerLateDay() {
        // 2 late days * 1000.00 * 1.50 = 3000.00
        assertEquals(new BigDecimal("3000.00"),
                new LateReturnFeeCalculator().calculate(rental(), LocalDate.of(2027, 1, 6)));
    }

    @Test
    void usesCustomMultiplier() {
        // 1 late day * 1000.00 * 2 = 2000.00
        assertEquals(new BigDecimal("2000.00"),
                new LateReturnFeeCalculator(new BigDecimal("2")).calculate(rental(), LocalDate.of(2027, 1, 5)));
    }

    @Test
    void rejectsInvalidMultiplier() {
        assertThrows(IllegalArgumentException.class, () -> new LateReturnFeeCalculator(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new LateReturnFeeCalculator(null));
    }
}
