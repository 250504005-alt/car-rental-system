package com.carrental.service;

import com.carrental.model.Rental;
import com.carrental.pricing.PricingStrategy;
import java.math.BigDecimal;
import java.util.Objects;

public class PricingService {
    private final PricingStrategy pricingStrategy;

    public PricingService(PricingStrategy pricingStrategy) {
        this.pricingStrategy = Objects.requireNonNull(
                pricingStrategy, "Fiyatlandırma stratejisi boş olamaz"
        );
    }

    public BigDecimal calculatePrice(Rental rental) {
        Objects.requireNonNull(rental, "Kiralama boş olamaz");

        BigDecimal price = Objects.requireNonNull(
                pricingStrategy.calculate(rental),
                "Hesaplanan ücret boş olamaz"
        );

        if (price.signum() < 0) {
            throw new IllegalArgumentException(
                    "Hesaplanan ücret negatif olamaz"
            );
        }

        return price;
    }
}

