# İş Kuralları

| Kod | Kural | Durum |
|---|---|---|
| BR-01 | Aynı araç, çakışan tarih aralıklarında ikinci kez kiralanamaz. | Uygulandı ve test edildi |
| BR-02 | Bir kiralamanın bitiş günü, başka bir kiralamanın başlangıç günü olabilir. | Test edildi |
| BR-03 | Kullanıma kapalı araç kiralanamaz. | Test edildi |
| BR-04 | Kiralama ücreti, gün sayısına ve seçilen fiyatlandırma stratejisine göre hesaplanır; seçilen ek hizmetlerin günlük ücretleri toplama eklenir. | Uygulandı ve test edildi |
| BR-05 | Yalnızca PENDING veya CONFIRMED rezervasyon iptal edilebilir. İptal edilen kayıt tarih aralığını artık bloke etmez. | Uygulandı ve test edildi |
| BR-06 | Öneri: Planlanan iade tarihinden sonraki her başlayan takvim günü için bir günlük araç ücreti gecikme bedeli alınır. Saat bazlı hesap istenirse ayrıca kararlaştırılmalıdır. | Hesaplama uygulandı ve test edildi (LateReturnFeeCalculator); iade akışına bağlanması ve onay bekliyor |
| BR-07 | Minimum kiralama süresi 1 gündür; iade tarihi alış tarihinden sonra olmalıdır. | Uygulandı |
| BR-08 | Öneri: Kiralama için müşteri en az 21 yaşında ve en az 2 yıldır ehliyet sahibi olmalıdır. Bu bir proje iş kuralı önerisidir, yasal koşul iddiası değildir. | Karar/onay ve uygulama bekliyor |
| BR-09 | Öneri: Ek hizmetler kiralama gün sayısı kadar günlük ücretlendirilir: sigorta 150 TL, GPS 50 TL, çocuk koltuğu 40 TL. | Uygulandı ve test edildi; ücretler için onay bekliyor |