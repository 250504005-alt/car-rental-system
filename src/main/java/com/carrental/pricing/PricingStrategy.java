package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculate(Rental rental);
}

