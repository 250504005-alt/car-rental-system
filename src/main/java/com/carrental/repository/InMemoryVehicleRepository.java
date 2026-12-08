package com.carrental.repository;

import com.carrental.model.Vehicle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryVehicleRepository implements VehicleRepository {
    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();

    @Override
    public void save(Vehicle vehicle) {
        Objects.requireNonNull(vehicle, "Araç boş olamaz");

        if (vehicles.containsKey(vehicle.getId())) {
            throw new IllegalArgumentException(
                    "Bu araç kimliği zaten kayıtlı: " + vehicle.getId()
            );
        }

        for (Vehicle existing : vehicles.values()) {
            if (existing.getLicensePlate().equals(vehicle.getLicensePlate())) {
                throw new IllegalArgumentException(
                        "Bu plaka zaten kayıtlı: " + vehicle.getLicensePlate()
                );
            }
        }

        vehicles.put(vehicle.getId(), vehicle);
    }

    @Override
    public List<Vehicle> findAll() {
        return List.copyOf(vehicles.values());
    }

    @Override
    public Optional<Vehicle> findById(String id) {
        Objects.requireNonNull(id, "Araç kimliği boş olamaz");
        return Optional.ofNullable(vehicles.get(id));
    }
}

