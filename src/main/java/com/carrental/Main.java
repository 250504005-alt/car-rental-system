package com.carrental;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.service.RentalService;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer(
                "C001",
                "Ayşe Yılmaz",
                "ayse@example.com",
                "0555 123 45 67"
        );

        Vehicle vehicle = new Vehicle(
                "V001",
                "34 ABC 123",
                "Toyota",
                "Corolla",
                2022,
                new BigDecimal("1500.00"),
                true
        );

        RentalService rentalService = new RentalService();

        Rental rental = rentalService.createRental(
                "R001",
                customer,
                vehicle,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3)
        );

        System.out.println(rental);
        System.out.println("Toplam ücret: " + rental.getTotalPrice() + " TL");
       System.out.println("Aynı tarihlerde araç müsait mi? "
        + rentalService.isAvailable(
                vehicle,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 3)
        ));
    }
}



