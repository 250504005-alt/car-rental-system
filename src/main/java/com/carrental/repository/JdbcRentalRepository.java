package com.carrental.repository;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class JdbcRentalRepository implements RentalRepository {
    private final String jdbcUrl;

    public JdbcRentalRepository(String jdbcUrl) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "JDBC adresi bos olamaz");

        String sql = """
                CREATE TABLE IF NOT EXISTS RENTAL (
                    ID VARCHAR(100) PRIMARY KEY,
                    CUSTOMER_ID VARCHAR(100) NOT NULL,
                    CUSTOMER_NAME VARCHAR(255) NOT NULL,
                    CUSTOMER_EMAIL VARCHAR(255) NOT NULL,
                    CUSTOMER_PHONE VARCHAR(100) NOT NULL,
                    VEHICLE_ID VARCHAR(100) NOT NULL,
                    VEHICLE_PLATE VARCHAR(50) NOT NULL,
                    VEHICLE_BRAND VARCHAR(100) NOT NULL,
                    VEHICLE_MODEL VARCHAR(100) NOT NULL,
                    VEHICLE_YEAR INT NOT NULL,
                    VEHICLE_RATE VARCHAR(1000) NOT NULL,
                    VEHICLE_AVAILABLE BOOLEAN NOT NULL,
                    PICKUP_DATE DATE NOT NULL,
                    RETURN_DATE DATE NOT NULL,
                    TOTAL_PRICE VARCHAR(1000) NOT NULL, STATUS VARCHAR(20) DEFAULT 'PENDING' NOT NULL
                )
                """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
            statement.execute(
                    "ALTER TABLE RENTAL ADD COLUMN IF NOT EXISTS "
                    + "STATUS VARCHAR(20) DEFAULT 'PENDING' NOT NULL"
            );
        } catch (SQLException e) {
            throw new IllegalStateException("RENTAL tablosu olusturulamadi", e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    @Override
    public void save(Rental rental) {
        Objects.requireNonNull(rental, "Kiralama bos olamaz");

        String sql = """
                MERGE INTO RENTAL (
                    ID, CUSTOMER_ID, CUSTOMER_NAME, CUSTOMER_EMAIL, CUSTOMER_PHONE,
                    VEHICLE_ID, VEHICLE_PLATE, VEHICLE_BRAND, VEHICLE_MODEL,
                    VEHICLE_YEAR, VEHICLE_RATE, VEHICLE_AVAILABLE,
                    PICKUP_DATE, RETURN_DATE, TOTAL_PRICE, STATUS
                ) KEY (ID) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Customer customer = rental.getCustomer();
        Vehicle vehicle = rental.getVehicle();

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, rental.getId());
            statement.setString(2, customer.getId());
            statement.setString(3, customer.getFullName());
            statement.setString(4, customer.getEmail());
            statement.setString(5, customer.getPhone());
            statement.setString(6, vehicle.getId());
            statement.setString(7, vehicle.getLicensePlate());
            statement.setString(8, vehicle.getBrand());
            statement.setString(9, vehicle.getModel());
            statement.setInt(10, vehicle.getYear());
            statement.setString(11, vehicle.getDailyRate().toPlainString());
            statement.setBoolean(12, vehicle.isAvailable());
            statement.setDate(13, Date.valueOf(rental.getPickupDate()));
            statement.setDate(14, Date.valueOf(rental.getReturnDate()));
            statement.setString(15, rental.getTotalPrice().toPlainString());
            statement.setString(16, rental.getStatus());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Kiralama kaydedilemedi", e);
        }
    }

    @Override
    public List<Rental> findAll() {
        List<Rental> rentals = new ArrayList<>();
        String sql = "SELECT * FROM RENTAL ORDER BY ID";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                Customer customer = new Customer(
                        results.getString("CUSTOMER_ID"),
                        results.getString("CUSTOMER_NAME"),
                        results.getString("CUSTOMER_EMAIL"),
                        results.getString("CUSTOMER_PHONE")
                );

                Vehicle vehicle = new Vehicle(
                        results.getString("VEHICLE_ID"),
                        results.getString("VEHICLE_PLATE"),
                        results.getString("VEHICLE_BRAND"),
                        results.getString("VEHICLE_MODEL"),
                        results.getInt("VEHICLE_YEAR"),
                        new BigDecimal(results.getString("VEHICLE_RATE")),
                        results.getBoolean("VEHICLE_AVAILABLE")
                );

                Rental rental = new Rental(
                        results.getString("ID"),
                        customer,
                        vehicle,
                        results.getDate("PICKUP_DATE").toLocalDate(),
                        results.getDate("RETURN_DATE").toLocalDate()
                ).withTotalPrice(
                        new BigDecimal(results.getString("TOTAL_PRICE"))
                ).withStatus(results.getString("STATUS"));

                rentals.add(rental);
            }
            return rentals;
        } catch (SQLException e) {
            throw new IllegalStateException("Kiralamalar okunamadi", e);
        }
    }
}