# Car Rental System

Software Design and Architecture dersi kapsamında geliştirilen **Car Rental System** projesi.

## Proje Özeti
Müşterilerin tarih aralığına ve araç tipine göre müsait araçları arayıp rezervasyon yapabildiği; ödeme, teslim ve iade süreçlerinin yönetildiği katmanlı mimariye sahip Java uygulamasıdır. Yönetici tarafı araç filosunu, fiyatları ve rezervasyonları yönetir.

## Teknolojiler
- **Dil:** Java 17+
- **Derleme ve Bağımlılık:** Maven
- **IDE:** NetBeans
- **Test:** JUnit 5
- **Veritabanı:** H2 (gömülü) + JDBC

## Tasarım Desenleri
Strategy (fiyatlandırma), State (rezervasyon yaşam döngüsü), Factory Method (araç üretimi), Observer (bildirim ve denetim kaydı), Repository (veri erişimi).

## Gereksinimler
- JDK 17 veya üzeri
- Apache Maven 3.8+ (NetBeans ile birlikte gelen Maven de kullanılabilir)
- Git

## Kurulum ve Çalıştırma

1. Projeyi klonlayın:
   ```
   git clone https://github.com/250504005-alt/car-rental-system.git
   cd car-rental-system
   ```
2. Derleyin ve tüm testleri çalıştırın:
   ```
   mvn clean test
   ```
   Tüm testler yeşil olmalıdır.
3. Uygulamayı çalıştırın:
   - **NetBeans:** Projeyi `File → Open Project` ile açın, `Main.java` dosyasına sağ tıklayıp `Run File` seçin.
   - Uygulama gömülü H2 veritabanını kullanır; veritabanı dosyası ilk çalıştırmada `data/` klasöründe otomatik oluşur (Git'e eklenmez).

## Klasör Yapısı
- `docs/`: Gereksinimler (FR, NFR), iş kuralları, katman kuralları, use case'ler, pattern gerekçeleri ve `schema.sql`
- `docs/adr/`: Mimari Karar Kayıtları (ADR)
- `docs/diagrams/`: PlantUML diyagram kaynakları (use case, state, package, component, deployment, ER, sequence)
- `docs/report/`: Final raporu
- `src/main/java/com/carrental/`: Katmanlı uygulama kaynak kodları
  (`model`, `service`, `repository`, `pricing`, `state`, `observer`, `factory`, `exception`, `ui`, `util`)
- `src/test/java/com/carrental/`: JUnit 5 testleri

## Katkı Kuralları
Çalışma düzeni için [CONTRIBUTING.md](CONTRIBUTING.md) dosyasına bakın. `main` dalına doğrudan push yapılmaz; her değişiklik pull request ile ve diğer ekip üyesinin incelemesiyle birleştirilir.
