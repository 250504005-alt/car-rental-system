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

/**
 * Coordinates rental creation, cancellation, return processing, and availability checks.
 */
public class RentalService {
    private final RentalRepository rentalRepository;
    private final PricingService pricingService;
    private final LateReturnFeeCalculator lateReturnFeeCalculator;

    /**
     * Creates a rental service backed by an in-memory repository and default pricing.
     */
    public RentalService() {
        this(new InMemoryRentalRepository());
    }

    /**
     * Creates a rental service with the given repository and default pricing/late-fee calculators.
     *
     * @param rentalRepository repository used to persist and query rentals
     */
    public RentalService(RentalRepository rentalRepository) {
        this(
                rentalRepository,
                new PricingService(new DailyPricingStrategy()),
                new LateReturnFeeCalculator()
        );
    }

    /**
     * Creates a rental service with custom repository and pricing service.
     *
     * @param rentalRepository repository used to persist and query rentals
     * @param pricingService   service used to calculate rental totals
     */
    public RentalService(
            RentalRepository rentalRepository,
            PricingService pricingService) {
        this(
                rentalRepository,
                pricingService,
                new LateReturnFeeCalculator()
        );
    }

    /**
     * Creates a rental service with all collaborators explicitly provided.
     *
     * @param rentalRepository        repository used to persist and query rentals
     * @param pricingService          service used to calculate rental totals
     * @param lateReturnFeeCalculator calculator used to compute late return charges
     */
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

    /**
     * Validates customer eligibility and vehicle availability, then creates and persists a rental.
     *
     * @param rentalId   unique identifier for the rental
     * @param customer   customer requesting the rental
     * @param vehicle    vehicle to be rented
     * @param pickupDate rental start date
     * @param returnDate planned rental end date
     * @return created rental record with calculated total price
     */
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

    /**
     * Cancels a pending or confirmed rental and releases its reserved dates.
     *
     * @param rentalId identifier of the rental to cancel
     * @return updated rental with {@code CANCELLED} status
     */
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

    /**
     * Processes a vehicle return, applies any late return fee, and marks the rental completed.
     *
     * @param rentalId         identifier of the rental being returned
     * @param actualReturnDate actual date the vehicle was returned
     * @return updated rental with final total price and {@code COMPLETED} status
     */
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

    /**
     * Checks whether a vehicle is available for the given pickup and return dates.
     *
     * @param vehicle    vehicle to check availability for
     * @param pickupDate desired start date
     * @param returnDate desired end date
     * @return {@code true} if the vehicle is active and has no overlapping non-cancelled rentals
     */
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
