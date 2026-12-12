# Fonksiyonel Olmayan Gereksinimler

| Kod | Gereksinim | Doğrulama |
|---|---|---|
| NFR-01 | Araç arama, 1.000 araçlık test verisinde 1 saniye içinde sonuç vermelidir. | Aynı ortamda tekrar edilen aramaların süresi ölçülür. |
| NFR-02 | Aynı araç için çakışan tarihlerde iki kiralama oluşturulmasına izin verilmemelidir. | Tam çakışma, kısmi çakışma ve bitişik tarih testleri çalıştırılır. |
| NFR-03 | Yeni bir fiyatlandırma kuralı, mevcut strateji sınıflarını değiştirmeden eklenebilmelidir. | Yeni bir PricingStrategy uygulaması eklenerek denenir. |
| NFR-04 | Service sınıfları somut veri deposu yerine repository arayüzlerine bağımlı olmalıdır. | Bağımlılıklar kod incelemesiyle kontrol edilir. |
| NFR-05 | Bellek içi ve JDBC repository uygulamaları aynı davranış testlerinden geçmelidir. | Ortak repository sözleşme testleri iki uygulamada çalıştırılır. |
| NFR-06 | Proje temiz bir ortamda README adımlarıyla derlenip test edilebilmelidir. | Temiz klonda Maven derleme ve test komutları çalıştırılır. |
| NFR-07 | JDBC sorgularında kullanıcı girdisi SQL metnine eklenmemeli, yalnızca PreparedStatement parametresi olarak verilmelidir. | Tüm JDBC kodu kod incelemesinde kontrol edilir; metin birleştirmeyle oluşturulmuş sorgu bulunmamalıdır. |
| NFR-08 | Para hesaplamalarında double/float kullanılmamalı, BigDecimal ile 2 basamak ve HALF_UP yuvarlama uygulanmalıdır. | Fiyat testleri (günlük, haftalık, sezonluk, indirim) sonuçları kuruşuna kadar doğrular. |
| NFR-09 | İş kuralı ihlalleri DomainException ile bildirilmeli ve arayüz bunları yakalayıp kullanıcıya anlaşılır mesaj göstermelidir; uygulama kapanmamalıdır. | assertThrows testleri ve konsolda geçersiz işlem denemesi yapılır. |
| NFR-10 | Tüm public sınıf ve metotlarda Javadoc bulunmalı, paketler arasında döngüsel bağımlılık olmamalıdır. | PR incelemesinde Javadoc, package diyagramında bağımlılık yönü kontrol edilir. |
| NFR-11 | Service, pricing ve state testleri veritabanı olmadan (bellek içi repository ile) çalışabilmelidir. | Testler H2 bağlantısı olmadan çalıştırılır ve geçer. |