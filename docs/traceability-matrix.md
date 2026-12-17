# Gereksinim İzlenebilirlik Matrisi (Traceability Matrix)

Bu tablo, **Car Rental System** projesindeki gereksinim ve iş kurallarının tasarım/kod bileşenleri ve JUnit testleriyle eşleşmesini gösterir.

| Kimlik / Kural | Açıklama / Kapsam | İlgili Sınıf / Bileşen | Doğrulayan Test(ler) |
| :--- | :--- | :--- | :--- |
| **FR-01 / UC-01** | Tarih aralığına göre müsait araç arama | `VehicleService`, `VehicleRepository` | `VehicleServiceTest`, `VehicleServiceRepositoryTest` |
| **FR-02 / UC-02** | Rezervasyon oluşturma ve çakışma kontrolü | `RentalService`, `Rental` | `RentalServiceTest`, `RentalServiceRepositoryTest` |
| **FR-03 / UC-05** | Rezervasyon iptali ve tarihlerin serbest bırakılması | `RentalService`, `CancelledState` | `RentalCancellationTest`, `ReservationStateTest` |
| **FR-04 / UC-03** | Fiyatlandırma stratejileri ve ek hizmet ücretleri | `PricingService`, `PricingStrategy`, `AdditionalService` | `PricingServiceTest`, `PricingStrategyTest`, `WeeklyAndSeasonalPricingTest`, `AdditionalServicePricingTest` |
| **FR-05 / UC-04 / BR-06** | Araç iadesi, durum güncellemesi ve geç iade gecikme ücreti | `RentalService`, `LateReturnFeeCalculator`, `CompletedState` | `RentalReturnBr06Test`, `LateReturnFeeCalculatorTest`, `EndToEndRentalFlowTest` |
| **BR-08** | Müşteri uygunluk kuralları (yaş ve ehliyet kıdemi) | `RentalService`, `Customer` | `RentalEligibilityBr08Test` |
| **State Pattern** | Rezervasyon yaşam döngüsü ve geçersiz geçiş engeli | `ReservationState`, `PendingState`, `ConfirmedState`, `ActiveState`, `CompletedState`, `CancelledState` | `ReservationStateTest` |
| **Observer Pattern** | Rezervasyon olaylarının gözlemcilere bildirilmesi | `ReservationEventPublisher`, `AuditLogger`, `EmailNotifier` | `ReservationObserverTest` |
| **Factory Method** | Araç türüne göre nesne ve varsayılan ücret üretimi | `VehicleFactory`, `VehicleType`, `Sedan`, `SUV`, `ElectricCar` | `VehicleFactoryTest`, `VehicleTypesTest` |
| **Repository Pattern** | In-Memory ve H2/JDBC kalıcı depolama sözleşmesi | `VehicleRepository`, `RentalRepository`, `InMemory*`, `Jdbc*` | `RepositoryContractTest`, `InMemoryVehicleRepositoryTest`, `JdbcVehicleRepositoryTest`, `JdbcRentalRepositoryTest` |
| **E2E Akış (6.5)** | Ara → Rezerve Et → Fiyatla/Onayla → Gecikmeli İade Et | `VehicleService`, `RentalService`, `PricingService` | `EndToEndRentalFlowTest` |
