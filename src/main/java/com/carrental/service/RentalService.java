package com.carrental.service;

import com.carrental.exception.InvalidReservationException;
import com.carrental.exception.VehicleNotAvailableException;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import com.carrental.pricing.LateReturnFeeCalculator;
import com.carrental.repository.InMemoryRentalRepository;
import com.carrental.repository.RentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class RentalService {
    private final RentalRepository rentalRepository;
    private final PricingService pricingService;
    private final LateReturnFeeCalculator lateReturnFeeCalculator;

    public RentalService() {
        this(new InMemoryRentalRepository());
    }

    public RentalService(RentalRepository rentalRepository) {
        this(
                rentalRepository,
                new PricingService(new DailyPricingStrategy()),
                new LateReturnFeeCalculator()
        );
    }

    public RentalService(
            RentalRepository rentalRepository,
            PricingService pricingService) {
        this(
                rentalRepository,
                pricingService,
                new LateReturnFeeCalculator()
        );
    }

    public RentalService(
            RentalRepository rentalRepository,
            PricingService pricingService,
            LateReturnFeeCalculator lateReturnFeeCalculator) {
        this.rentalRepository = Objects.requireNonNull(
                rentalRepository, "Kiralama deposu bos olamaz"
        );
        this.pricingService = Objects.requireNonNull(
                pricingService, "Fiyatlandirma servisi bos olamaz"
        );
        this.lateReturnFeeCalculator = Objects.requireNonNull(
                lateReturnFeeCalculator, "Gecikme bedeli hesaplayicisi bos olamaz"
        );
    }

    public Rental createRental(
            String rentalId,
            Customer customer,
            Vehicle vehicle,
            LocalDate pickupDate,
            LocalDate returnDate) {

        if (customer.getAge() < Customer.MIN_RENTAL_AGE) {
            throw new IllegalArgumentException(
                    "BR-08 ihlali: Musteri en az " + Customer.MIN_RENTAL_AGE + " yasinda olmalidir."
            );
        }
        if (customer.getLicenseYears() < Customer.MIN_LICENSE_YEARS) {
            throw new IllegalArgumentException(
                    "BR-08 ihlali: Musteri en az " + Customer.MIN_LICENSE_YEARS + " yildir ehliyet sahibi olmalidir."
            );
        }

        Rental rental = new Rental(
                rentalId, customer, vehicle, pickupDate, returnDate
        );

        for (Rental existing : rentalRepository.findAll()) {
            if (existing.getId().equals(rentalId)) {
                throw new IllegalArgumentException(
                        "Bu kiralama kimligi zaten kullaniliyor: " + rentalId
                );
            }
        }

        if (!isAvailable(vehicle, pickupDate, returnDate)) {
            throw new VehicleNotAvailableException(
                    "Arac secilen tarihlerde musait degil"
            );
        }

        Rental pricedRental = rental.withTotalPrice(
                pricingService.calculatePrice(rental)
        );

        rentalRepository.save(pricedRental);
        return pricedRental;
    }

    public Rental cancelRental(String rentalId) {
        Objects.requireNonNull(rentalId, "Kiralama kimligi bos olamaz");

        for (Rental existing : rentalRepository.findAll()) {
            if (existing.getId().equals(rentalId)) {
                if (!existing.getStatus().equals("PENDING")
                        && !existing.getStatus().equals("CONFIRMED")) {
                    throw new InvalidReservationException(
                            "Bu durumdaki kiralama iptal edilemez: "
                            + existing.getStatus()
                    );
                }

                Rental cancelled = existing.withStatus("CANCELLED");
                rentalRepository.save(cancelled);
                return cancelled;
            }
        }
        throw new IllegalArgumentException("Kiralama bulunamadi: " + rentalId);
    }

    public Rental returnRental(String rentalId, LocalDate actualReturnDate) {
        Objects.requireNonNull(rentalId, "Kiralama kimligi bos olamaz");
        Objects.requireNonNull(actualReturnDate, "Gerceklesen iade tarihi bos olamaz");

        for (Rental existing : rentalRepository.findAll()) {
            if (existing.getId().equals(rentalId)) {
                if ("CANCELLED".equals(existing.getStatus())
                        || "COMPLETED".equals(existing.getStatus())) {
                    throw new InvalidReservationException(
                            "Bu durumdaki kiralama iade alinamaz: " + existing.getStatus()
                    );
                }
                if (actualReturnDate.isBefore(existing.getPickupDate())) {
                    throw new IllegalArgumentException(
                            "Gerceklesen iade tarihi alis tarihinden once olamaz"
                    );
                }

                BigDecimal baseTotal = existing.getTotalPrice() != null
                        ? existing.getTotalPrice()
                        : pricingService.calculatePrice(existing);
                BigDecimal lateFee = lateReturnFeeCalculator.calculate(existing, actualReturnDate);
                BigDecimal finalTotal = baseTotal.add(lateFee);

                Rental returned = existing
                        .withTotalPrice(finalTotal)
                        .withStatus("COMPLETED");
                rentalRepository.save(returned);
                return returned;
            }
        }
        throw new IllegalArgumentException("Kiralama bulunamadi: " + rentalId);
    }

    public boolean isAvailable(
            Vehicle vehicle,
            LocalDate pickupDate,
            LocalDate returnDate) {

        Objects.requireNonNull(vehicle, "Arac bos olamaz");
        Objects.requireNonNull(pickupDate, "Alis tarihi bos olamaz");
        Objects.requireNonNull(returnDate, "Iade tarihi bos olamaz");

        if (!returnDate.isAfter(pickupDate)) {
            throw new IllegalArgumentException(
                    "Iade tarihi, alis tarihinden sonra olmalidir"
            );
        }

        if (!vehicle.isAvailable()) {
            return false;
        }

        for (Rental existing : rentalRepository.findAll()) {
            boolean sameVehicle =
                    existing.getVehicle().getId().equals(vehicle.getId());

            boolean overlaps =
                    pickupDate.isBefore(existing.getReturnDate())
                    && returnDate.isAfter(existing.getPickupDate());

            if (sameVehicle && overlaps && !existing.getStatus().equals("CANCELLED")) {
                return false;
            }
        }

        return true;
    }
}
