package com.carrental.repository;

import com.carrental.model.Rental;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InMemoryRentalRepository implements RentalRepository {
    private final List<Rental> rentals = new ArrayList<>();

    @Override
    public List<Rental> findAll() {
        return List.copyOf(rentals);
    }

    @Override
    public void save(Rental rental) {
        rentals.add(Objects.requireNonNull(rental, "Kiralama boş olamaz"));
    }
}

