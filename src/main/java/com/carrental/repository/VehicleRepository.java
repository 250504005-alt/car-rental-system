package com.carrental.repository;

import com.carrental.model.Vehicle;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    void save(Vehicle vehicle);

    List<Vehicle> findAll();

    Optional<Vehicle> findById(String id);
}

