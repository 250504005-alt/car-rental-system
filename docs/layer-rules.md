# Katmanlar Arası Bağımlılık Kuralları

- Arayüz (UI) katmanı, işlemleri Service katmanı üzerinden başlatır.
- Service katmanı iş kurallarını uygular; veri erişimi için Repository arayüzlerini kullanır.
- Repository uygulamaları, bu arayüzleri kullanarak veriyi saklar ve okur.
- Model sınıfları UI, Service veya Repository katmanlarına bağımlı olmamalıdır.
- Service sınıfları doğrudan `InMemory...` veya gelecekteki JDBC sınıflarına bağımlı olmamalıdır. Repository arayüzü constructor üzerinden verilmelidir.
- Bağımlılık yönü tersine dönmemelidir: Repository, Service'i; Service de UI'ı çağırmamalıdır.

Bu belge hedeflenen mimari kuralları tanımlar. Mevcut kodun tamamının bu kurallara uyduğu ayrıca kontrol edilecektir.
