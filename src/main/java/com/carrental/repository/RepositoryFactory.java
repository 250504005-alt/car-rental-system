package com.carrental.repository;

public final class RepositoryFactory {
    private RepositoryFactory() {}

    public record Repositories(VehicleRepository vehicles, RentalRepository rentals) {}

    public static Repositories jdbc(String jdbcUrl) {
        return new Repositories(
                new JdbcVehicleRepository(jdbcUrl),
                new JdbcRentalRepository(jdbcUrl));
    }

    public static Repositories inMemory() {
        return new Repositories(
                new InMemoryVehicleRepository(),
                new InMemoryRentalRepository());
    }
}