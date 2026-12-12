package com.carrental.repository;

import com.carrental.model.Vehicle;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JdbcVehicleRepository implements VehicleRepository {
    private final String jdbcUrl;

    public JdbcVehicleRepository(String jdbcUrl) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl);
        String sql = """
                CREATE TABLE IF NOT EXISTS VEHICLE (
                    ID VARCHAR(100) PRIMARY KEY,
                    LICENSE_PLATE VARCHAR(50) NOT NULL,
                    BRAND VARCHAR(100) NOT NULL,
                    MODEL VARCHAR(100) NOT NULL,
                    VEHICLE_YEAR INT NOT NULL,
                    DAILY_RATE DECIMAL(12, 2) NOT NULL,
                    AVAILABLE BOOLEAN NOT NULL
                )
                """;
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("VEHICLE tablosu olusturulamadi", e);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    @Override
    public void save(Vehicle vehicle) {
        Objects.requireNonNull(vehicle);
        String sql = """
                MERGE INTO VEHICLE
                    (ID, LICENSE_PLATE, BRAND, MODEL, VEHICLE_YEAR, DAILY_RATE, AVAILABLE)
                KEY (ID) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, vehicle.getId());
            statement.setString(2, vehicle.getLicensePlate());
            statement.setString(3, vehicle.getBrand());
            statement.setString(4, vehicle.getModel());
            statement.setInt(5, vehicle.getYear());
            statement.setBigDecimal(6, vehicle.getDailyRate());
            statement.setBoolean(7, vehicle.isAvailable());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Arac kaydedilemedi", e);
        }
    }

    @Override
    public List<Vehicle> findAll() {
        String sql = "SELECT * FROM VEHICLE";
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                vehicles.add(toVehicle(results));
            }
            return vehicles;
        } catch (SQLException e) {
            throw new IllegalStateException("Araclar okunamadi", e);
        }
    }

    @Override
    public Optional<Vehicle> findById(String id) {
        String sql = "SELECT * FROM VEHICLE WHERE ID = ?";
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet results = statement.executeQuery()) {
                return results.next()
                        ? Optional.of(toVehicle(results))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Arac okunamadi", e);
        }
    }

    private Vehicle toVehicle(ResultSet results) throws SQLException {
        return new Vehicle(
                results.getString("ID"),
                results.getString("LICENSE_PLATE"),
                results.getString("BRAND"),
                results.getString("MODEL"),
                results.getInt("VEHICLE_YEAR"),
                results.getBigDecimal("DAILY_RATE"),
                results.getBoolean("AVAILABLE")
        );
    }
}