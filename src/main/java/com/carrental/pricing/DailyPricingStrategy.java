package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;
import java.util.Objects;

public class DailyPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculate(Rental rental) {
        Objects.requireNonNull(rental, "Kiralama boş olamaz");
        return rental.getTotalPrice();
    }
}

