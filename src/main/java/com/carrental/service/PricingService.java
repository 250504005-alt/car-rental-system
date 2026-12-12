package com.carrental.service;

import com.carrental.model.AdditionalService;
import com.carrental.model.Rental;
import com.carrental.pricing.PricingStrategy;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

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

    /**
     * Calculates the rental price plus the fees of the selected add-ons (FR-03, FR-04).
     * Duplicate add-ons are charged only once.
     *
     * @param rental the rental to price
     * @param services selected add-ons, may be empty but not null
     * @return strategy price plus add-on fees
     */
    public BigDecimal calculateTotal(Rental rental, Set<AdditionalService> services) {
        Objects.requireNonNull(services, "Ek hizmet listesi boş olamaz");

        BigDecimal total = calculatePrice(rental);
        for (AdditionalService service : new LinkedHashSet<>(services)) {
            total = total.add(service.calculateFee(rental.getRentalDays()));
        }
        return total;
    }
}
