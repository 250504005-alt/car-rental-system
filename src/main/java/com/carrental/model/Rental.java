package com.carrental.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Rental {
    private final String id;
    private final Customer customer;
    private final Vehicle vehicle;
    private final LocalDate pickupDate;
    private final LocalDate returnDate;
    private final BigDecimal totalPrice;
    private final String status;

    public Rental(
            String id,
            Customer customer,
            Vehicle vehicle,
            LocalDate pickupDate,
            LocalDate returnDate) {
        this(id, customer, vehicle, pickupDate, returnDate, null, "PENDING");
    }

    private Rental(
            String id,
            Customer customer,
            Vehicle vehicle,
            LocalDate pickupDate,
            LocalDate returnDate,
            BigDecimal quotedPrice, String status) {

        this.id = Objects.requireNonNull(id, "Kiralama kimliği boş olamaz");
        this.customer = Objects.requireNonNull(customer, "Müşteri boş olamaz");
        this.vehicle = Objects.requireNonNull(vehicle, "Araç boş olamaz");
        this.pickupDate = Objects.requireNonNull(pickupDate, "Alış tarihi boş olamaz");
        this.returnDate = Objects.requireNonNull(returnDate, "İade tarihi boş olamaz");

        if (!returnDate.isAfter(pickupDate)) {
            throw new IllegalArgumentException(
                    "İade tarihi, alış tarihinden sonra olmalıdır"
            );
        }

        BigDecimal dailyTotal = vehicle.getDailyRate()
                .multiply(BigDecimal.valueOf(getRentalDays()));

        this.status = Objects.requireNonNull(status, "Durum bos olamaz");
        switch (status) {
            case "PENDING", "CONFIRMED", "ACTIVE", "COMPLETED", "CANCELLED" -> { }
            default -> throw new IllegalArgumentException("Gecersiz durum: " + status);
        }

        this.totalPrice = quotedPrice == null ? dailyTotal : quotedPrice;

        if (this.totalPrice.signum() < 0) {
            throw new IllegalArgumentException("Toplam ücret negatif olamaz");
        }
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public long getRentalDays() {
        return ChronoUnit.DAYS.between(pickupDate, returnDate);
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public Rental withStatus(String newStatus) {
        return new Rental(
                id, customer, vehicle, pickupDate, returnDate, totalPrice, newStatus
        );
    }

    public Rental withTotalPrice(BigDecimal price) {
        Objects.requireNonNull(price, "Toplam ücret boş olamaz");

        return new Rental(
                id, customer, vehicle, pickupDate, returnDate, price, status
        );
    }

    @Override
    public String toString() {
        return "Kiralama " + id
                + ": " + customer.getFullName()
                + " — " + vehicle
                + ", " + getRentalDays() + " gün";
    }
}
