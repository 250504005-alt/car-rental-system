# Faz 4.1 — Fiyat, araç üretimi ve veri erişimi

## Strategy — Fiyatlandırma

- **Problem:** Günlük, haftalık ve sezonluk fiyatlar tek bir `if/else` bloğunda hesaplanırsa her yeni kural aynı servisi değiştirmeyi gerektirir.
- **Çözüm (UML özeti):** `PricingService → PricingStrategy ← DailyPricing, WeeklyPricing, SeasonalPricing, DiscountPricing`. Servis hesabı seçilen stratejiye bırakır.
- **Kazanım:** Open/Closed ilkesini destekler. Yeni fiyat kuralı, hesaplama servisi değiştirilmeden eklenebilir ve ayrı test edilebilir.
- **Maliyet:** Her kural ayrı bir sınıf gerektirir ve hangi stratejinin kullanılacağı belirlenmelidir. Buna karşılık kurallar birbirinden bağımsız değiştirilebilir.

## Factory Method — Araç oluşturma

- **Problem:** Sedan, SUV ve elektrikli araç üretimi farklı çağrı noktalarına dağılırsa her yeni araç tipi birden fazla yeri değiştirmeyi gerektirebilir.
- **Çözüm (UML özeti):** `VehicleFactory.createVehicle(): Vehicle` hedef tasarımda fabrika metodudur. Somut `SedanFactory`, `SuvFactory` ve `ElectricCarFactory` kendi araç türünü üretir.
- **Kazanım:** Nesne oluşturma sorumluluğu istemciden ayrılır. Yeni bir araç ve fabrikası eklenirken mevcut fabrika sınıflarını değiştirmek gerekmez.
- **Maliyet:** Her araç tipi için fabrika sınıfı gerekir. Bu ek yapı, üretim kuralları araç tipine göre farklılaştığında anlamlıdır.

## Repository — Veri erişimi

- **Problem:** Servis katmanı doğrudan JDBC ve SQL kullanırsa iş kurallarını veritabanı olmadan test etmek ve depolama yöntemini değiştirmek zorlaşır.
- **Çözüm (UML özeti):** `RentalService → RentalRepository ← InMemoryRentalRepository, JdbcRentalRepository`. Hedef tasarımda `VehicleRepository` de aynı ayrımı araç verisi için sağlar.
- **Kazanım:** Dependency Inversion ilkesini destekler. İş kuralları bellek içi depolamayla test edilebilir; kalıcı depolamaya geçerken servis kodu değişmez.
- **Maliyet:** Arayüz ve ayrı uygulamalar bakım gerektirir. İki uygulamanın aynı davranışı sunduğu Faz 6.4'te ortak testlerle doğrulanır.