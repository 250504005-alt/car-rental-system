package com.carrental.repository;

import com.carrental.model.Rental;
import java.util.List;

public interface RentalRepository {
    List<Rental> findAll();

    void save(Rental rental);
}
