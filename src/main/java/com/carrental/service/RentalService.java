package com.carrental.service;

import com.carrental.exception.InvalidReservationException;
import com.carrental.exception.VehicleNotAvailableException;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import com.carrental.repository.InMemoryRentalRepository;
import com.carrental.repository.RentalRepository;
import java.time.LocalDate;
import java.util.Objects;

public class RentalService {
    private final RentalRepository rentalRepository;
    private final PricingService pricingService;

    public RentalService() {
        this(new InMemoryRentalRepository());
    }

    public RentalService(RentalRepository rentalRepository) {
        this(
                rentalRepository,
                new PricingService(new DailyPricingStrategy())
        );
    }

    public RentalService(
            RentalRepository rentalRepository,
            PricingService pricingService) {
        this.rentalRepository = Objects.requireNonNull(
                rentalRepository, "Kiralama deposu boş olamaz"
        );
        this.pricingService = Objects.requireNonNull(
                pricingService, "Fiyatlandırma servisi boş olamaz"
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
                    "BR-08 ihlali: Müşteri en az " + Customer.MIN_RENTAL_AGE + " yaşında olmalıdır."
            );
        }
        if (customer.getLicenseYears() < Customer.MIN_LICENSE_YEARS) {
            throw new IllegalArgumentException(
                    "BR-08 ihlali: Müşteri en az " + Customer.MIN_LICENSE_YEARS + " yıldır ehliyet sahibi olmalıdır."
            );
        }

        Rental rental = new Rental(
                rentalId, customer, vehicle, pickupDate, returnDate
        );

        for (Rental existing : rentalRepository.findAll()) {
            if (existing.getId().equals(rentalId)) {
                throw new IllegalArgumentException(
                        "Bu kiralama kimliği zaten kullanılıyor: " + rentalId
                );
            }
        }

        if (!isAvailable(vehicle, pickupDate, returnDate)) {
            throw new VehicleNotAvailableException(
                    "Araç seçilen tarihlerde müsait değil"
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

    public boolean isAvailable(
            Vehicle vehicle,
            LocalDate pickupDate,
            LocalDate returnDate) {

        Objects.requireNonNull(vehicle, "Araç boş olamaz");
        Objects.requireNonNull(pickupDate, "Alış tarihi boş olamaz");
        Objects.requireNonNull(returnDate, "İade tarihi boş olamaz");

        if (!returnDate.isAfter(pickupDate)) {
            throw new IllegalArgumentException(
                    "İade tarihi, alış tarihinden sonra olmalıdır"
            );
        }

        if (!vehicle.isAvailable()) {
            return false;
        }

        for (Rental existing : rentalRepository.findAll()) {
            boolean sameVehicle =
                    existing.getVehicle().getId().equals(vehicle.getId());

            // İade gününde başlayan yeni kiralama çakışmaz.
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
