package com.carrental.service;

import com.carrental.model.Vehicle;
import com.carrental.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final RentalService rentalService;

    public VehicleService(
            VehicleRepository vehicleRepository,
            RentalService rentalService) {
        this.vehicleRepository = Objects.requireNonNull(
                vehicleRepository, "Araç deposu boş olamaz"
        );
        this.rentalService = Objects.requireNonNull(
                rentalService, "Kiralama servisi boş olamaz"
        );
    }

    public List<Vehicle> findAvailableVehicles(
            LocalDate pickupDate,
            LocalDate returnDate) {

        Objects.requireNonNull(pickupDate, "Alış tarihi boş olamaz");
        Objects.requireNonNull(returnDate, "İade tarihi boş olamaz");

        if (!returnDate.isAfter(pickupDate)) {
            throw new IllegalArgumentException(
                    "İade tarihi, alış tarihinden sonra olmalıdır"
            );
        }

        List<Vehicle> availableVehicles = new ArrayList<>();

        for (Vehicle vehicle : vehicleRepository.findAll()) {
            if (rentalService.isAvailable(
                    vehicle, pickupDate, returnDate)) {
                availableVehicles.add(vehicle);
            }
        }

        return List.copyOf(availableVehicles);
    }
}
