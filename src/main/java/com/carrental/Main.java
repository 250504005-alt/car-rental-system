package com.carrental;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.repository.RepositoryFactory;
import com.carrental.repository.RentalRepository;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.RentalService;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {
        // Pass the project directory as the first program argument.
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

        LocalDate pickup = LocalDate.now().plusDays(1);
        LocalDate returnDate = pickup.plusDays(2);

        System.out.println("Database: " + databasePath);
        System.out.println("Saved rentals before: " + rentals.findAll().size());

        if (rentalService.isAvailable(vehicle, pickup, returnDate)) {
            Rental rental = rentalService.createRental(
                    "R-" + UUID.randomUUID(),
                    customer,
                    vehicle,
                    pickup,
                    returnDate
            );
            System.out.println("Created: " + rental);
            System.out.println("Total price: " + rental.getTotalPrice());
        } else {
            System.out.println("Vehicle is not available for these dates.");
        }

        System.out.println("Saved rentals after: " + rentals.findAll().size());
    }
}