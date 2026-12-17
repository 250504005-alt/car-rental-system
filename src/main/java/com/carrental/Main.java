package com.carrental;

import com.carrental.model.AdditionalService;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import com.carrental.repository.RentalRepository;
import com.carrental.repository.RepositoryFactory;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.PricingService;
import com.carrental.service.RentalService;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {
        String projectDirectory = args.length > 0
                ? args[0]
                : System.getProperty("user.dir");

        String databasePath = Path.of(projectDirectory, "data", "car-rental")
                .toAbsolutePath()
                .toString()
                .replace('\\', '/');
        String jdbcUrl = "jdbc:h2:file:" + databasePath;

        var repositories = RepositoryFactory.jdbc(jdbcUrl);
        VehicleRepository vehicles = repositories.vehicles();
        RentalRepository rentals = repositories.rentals();
        RentalService rentalService = new RentalService(rentals);
        PricingService pricingService = new PricingService(new DailyPricingStrategy());

        Vehicle vehicle = vehicles.findById("V001").orElseGet(() -> {
            Vehicle newVehicle = new Vehicle(
                    "V001", "34 ABC 123", "Toyota", "Corolla",
                    2022, new BigDecimal("1500.00"), true
            );
            vehicles.save(newVehicle);
            return newVehicle;
        });

        Customer customer = new Customer(
                "C001", "Ayse Yilmaz", "ayse@example.com", "0555 123 45 67"
        );

        long offsetDays = 1L + rentals.findAll().size() * 7L;
        LocalDate pickup = LocalDate.now().plusDays(offsetDays);
        LocalDate returnDate = pickup.plusDays(3);
        Set<AdditionalService> selectedServices = EnumSet.of(
                AdditionalService.INSURANCE,
                AdditionalService.GPS
        );

        System.out.println("Database: " + databasePath);
        System.out.println("Saved rentals before: " + rentals.findAll().size());

        if (rentalService.isAvailable(vehicle, pickup, returnDate)) {
            String rentalId = "R-" + UUID.randomUUID().toString().substring(0, 8);
            Rental rental = rentalService.createRental(
                    rentalId,
                    customer,
                    vehicle,
                    pickup,
                    returnDate
            );

            BigDecimal pricedTotal = pricingService.calculateTotal(rental, selectedServices);
            Rental pricedRental = rental
                    .withTotalPrice(pricedTotal)
                    .withStatus("CONFIRMED");
            rentals.save(pricedRental);

            System.out.println("Created: " + pricedRental);
            System.out.println("Status: " + pricedRental.getStatus());
            System.out.println("Base price: " + pricingService.calculatePrice(rental));
            System.out.println("Total price with add-ons: " + pricedRental.getTotalPrice());
        } else {
            System.out.println("Vehicle is not available for these dates.");
        }

        System.out.println("Saved rentals after: " + rentals.findAll().size());
    }
}
