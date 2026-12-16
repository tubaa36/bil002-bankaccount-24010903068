<div align="center">

**Sakarya Uygulamalı Bilimler Üniversitesi**

BIL 002 — Yazılım Doğrulama ve Sınama

# BIL 002 Dönem Projesi Test Raporu

Kısım 1: BankAccount API Testleri · Kısım 2: Selenium + Cucumber

</div>

| | |
| --- | --- |
| **Ad Soyad** | Pamuk Tuba Çelik |
| **Öğrenci Numarası** | 24010903068 |
| **Ders Sorumlusu** | Dr. Öğr. Üyesi Muhammed Yusuf Küçükkara |
| **Kısım 1 GitHub Repo** | https://github.com/tubaa36/bil002-bankaccount-24010903068 |
| **Kısım 2 GitHub Repo** | https://github.com/tubaa36/bil002-selenium-24010903068 |
| **Tarih** | Aralık 2026 |

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

Kullanılan araçlar:

- **Checkstyle** (Maven eklentisi): `mvn checkstyle:check` sonucu **0 ihlal**, `BUILD SUCCESS`. Checkstyle ihlali CI'da pipeline'ı kırdığı için her push öncesinde çalıştırılmıştır.
- **SonarQube for IDE** (IntelliJ eklentisi, eski adıyla SonarLint): `src/main` klasöründeki tüm dosyalar tek seferde taranmıştır. Eklenti yerelde çalışır, bir SonarQube sunucusuna bağlı değildir.

Tarama sonucu **6 bulgu, 5 dosya** (aşağıdaki tablo). Önem sütunu eklentideki simge ve etiketlere göre yazılmıştır. `src/main` altındaki kod, ödevin kuralı gereği değiştirilmemiştir.

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|---|---|---|---|---|
| 1 | SonarQube for IDE | `AccountService.java:200` | `java:S1172`: kullanılmayan metot parametresi `target` (`validateTransferParties`) | Orta (bakım) | Alıcı hesabın durumu hiç kontrol edilmiyor. Bu bulgu, kara kutu testlerinin yakaladığı **H-06**'nın (hedef hesap durumu kontrol edilmiyor) kaynağını işaret ediyor. |
| 2 | SonarQube for IDE | `TransactionService.java:29` | `java:S6213`: metot adı `record`, Java 16'dan beri kısıtlı bir tanımlayıcı | Orta (bakım) | İşlevsel hata değil. Ad kafa karıştırıcı olabilir, `saveTransaction` gibi bir ad önerilir. |
| 3 | SonarQube for IDE | `Account.java:56` | `java:S8688`: `.now()` çağrısı `ZoneId` ya da `Clock` verilmeden yapılmış | Düşük (bilgi) | Sonuç sunucunun saat dilimine bağlı. Taşınabilirlik ve test edilebilirlik sorunu. |
| 4 | SonarQube for IDE | `Account.java:63` | `java:S8688`: aynı kural | Düşük (bilgi) | Yukarıdakiyle aynı. |
| 5 | SonarQube for IDE | `Transaction.java:59` | `java:S8688`: aynı kural | Düşük (bilgi) | Yukarıdakiyle aynı. |
| 6 | SonarQube for IDE | `GlobalExceptionHandler.java:71` | `java:S8688`: aynı kural | Düşük (bilgi) | Yukarıdakiyle aynı. |
| 7 | Checkstyle | Tüm proje | `mvn checkstyle:check` | İhlal yok | 0 ihlal, `BUILD SUCCESS`. |

![SonarQube for IDE: AccountService.java bulgusu (java:S1172)](img/sonar-accountservice.png)

![SonarQube for IDE: TransactionService.java bulgusu (java:S6213)](img/sonar-transactionservice.png)

![SonarQube for IDE: src/main taramasının tüm bulguları (6 bulgu, 5 dosya)](img/sonar-tum-main.png)

**Yorum:** Statik analiz yalnızca biçimsel ve bakım sorunlarını buldu. Bölüm 9'daki 14 hatanın hiçbiri (sınır değer, durum kontrolü, faiz hesabı, eşzamanlılık gibi iş kuralı hataları) araç tarafından işaretlenmedi. Tek ilişki, 1. satırdaki kullanılmayan `target` parametresi ile H-06 arasındadır. Bu hatalar ancak gereksinimden beklenen sonucu türetip çalıştıran testlerle bulunabildi.

## 2. Kara Kutu Test Vakaları

Test sınıfı: `src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java`

Testler yalnızca Gereksinimler belgesine bakılarak yazılmıştır.

Toplam kara kutu test sayısı: **93** (EP: 47, BVA: 14, Karar tablosu: 19, Durum geçişi: 13).
Bunlardan **75'i geçer**, **18'i kasıtlı bir hatayı yakaladığı için** `@Tag("hata")` ile etiketlidir ve kırmızıdır.

```
mvn test -DexcludedGroups=hata   → etiketsiz testler (yeşil olmalı)
mvn test -Dgroups=hata           → hatayı yakalayan 18 test (kırmızı olması beklenir)
```

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Test Metodu | Kural | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|
| EP-01 | `deposit_gecerliMiktar_basarili` | R-2.5 | STANDARD, bakiye 100, yatır 500 | Bakiye 600 | Bakiye 600 | ✔ |
| EP-02 | `deposit_sifirMiktar_reddedilmeli` | R-2.2 | Bakiye 100, yatır 0 | Reddedilir, bakiye 100 | İşlem kabul edildi | ✘ (H-01) |
| EP-03 | `deposit_negatifMiktar_reddedilmeli` | R-2.2 | Bakiye 100, yatır -50 | Reddedilir, bakiye 100 | Reddedildi, bakiye 100 | ✔ |
| EP-04 | `deposit_dondurulmusHesap_reddedilmeli` | R-2.3 | FROZEN hesaba (bakiye 100) yatır 50 | InvalidAccountStateException, bakiye 100 | Reddedildi, bakiye 100 | ✔ |
| EP-05 | `deposit_kapaliHesap_reddedilmeli` | R-2.3 | CLOSED hesaba yatır 50 | InvalidAccountStateException | Reddedildi | ✔ |
| EP-06 | `deposit_premiumGecerliMiktar_basarili` | R-2.4 | PREMIUM (bakiye 0), yatır 30.000 | Bakiye 30.000 | Bakiye 30.000 | ✔ |
| EP-07 | `createAccount_gecersizHesapTuru_reddedilmeli` | R-1.2 | Tür "GOLD" | Reddedilir | Reddedildi | ✔ |
| EP-08 | `createAccount_bosIsim_reddedilmeli` | R-1.1 | İsim "   " (yalnızca boşluk) | Reddedilir | Reddedildi | ✔ |
| EP-09 | `createAccount_negatifBaslangicBakiyesi_reddedilmeli` | R-1.4 | Başlangıç bakiyesi -1 | Reddedilir | Hesap açıldı | ✘ (H-02) |
| EP-10 | `withdraw_sifirMiktar_reddedilmeli` | R-3.2 | Bakiye 100, çek 0 | Reddedilir, bakiye 100 | Reddedildi, bakiye 100 | ✔ |
| EP-11 | `withdraw_negatifMiktar_reddedilmeli` | R-3.2 | Bakiye 100, çek -10 | Reddedilir, bakiye 100 | Reddedildi, bakiye 100 | ✔ |
| EP-12 | `withdraw_dondurulmusHesap_reddedilmeli` | R-3.3 | FROZEN hesaptan (bakiye 100) çek 50 | InvalidAccountStateException, bakiye 100 | Çekim kabul edildi | ✘ (H-08) |
| EP-13 | `withdraw_kapaliHesap_reddedilmeli` | R-3.3 | CLOSED hesaptan (bakiye 0) çek 10 | Reddedilir | Reddedildi (yetersiz bakiye nedeniyle; durum kontrolü EP-13b ile ayrıca sınandı) | ✔ |
| EP-13b | `withdraw_kapaliHesap_durumHatasiVermeli` | R-3.3 | CLOSED hesaptan (bakiye 100, H-04 sayesinde kapatılabildi) çek 50 | InvalidAccountStateException | InvalidAccountStateException fırlatılmadı | ✘ (H-08) |
| EP-14 | `withdraw_gecerliMiktar_bakiyeDuser` | R-3.6 | Bakiye 1000, çek 200 | Bakiye 800 | Bakiye 800 | ✔ |
| EP-15 | `createAccount_nullIsim_reddedilmeli` | R-1.1 | İsim null | Reddedilir | Reddedildi | ✔ |
| EP-16 | `createAccount_kucukHarfTur_reddedilmeli` | R-1.2 | Tür "standard" | Reddedilir | Reddedildi | ✔ |
| EP-17 | `createAccount_yeniHesapAktif` | R-1.6 | Yeni hesap | Durum ACTIVE | ACTIVE | ✔ |
| EP-18 | `createAccount_hesapNumarasiFormatiVeBenzersizligi` | R-1.5 | 50 hesap aç | 10 hane, ilk hane ≠ 0, hepsi benzersiz | Koşullar sağlandı | ✔ |
| EP-19 | `createAccount_bosStringIsim_reddedilmeli` | R-1.1 | İsim "" | Reddedilir | Reddedildi | ✔ |
| EP-20 | `createAccount_nullHesapTuru_reddedilmeli` | R-1.2 | Tür null | Reddedilir | Reddedildi | ✔ |
| EP-21 | `createAccount_karisikHarfliTur_reddedilmeli` | R-1.2 | Tür "Standard" | Reddedilir | Reddedildi | ✔ |
| EP-22 | `createAccount_boslukluTur_reddedilmeli` | R-1.2 | Tür " PREMIUM" (başta boşluk) | Reddedilir | Reddedildi | ✔ |
| EP-23 | `createAccount_nullBaslangicBakiyesi_sifirOlmali` | R-1.3 | Başlangıç bakiyesi null | Bakiye 0.0 | Bakiye 0.0 | ✔ |
| EP-24 | `createAccount_eszamanliAcilis_benzersizNumara` | R-1.5 | 10 iş parçacığıyla 50 eşzamanlı hesap açma | 50 benzersiz numara | 50 benzersiz numara | ✔ |
| EP-25 | `createAccount_acilistaIslemKaydiOlusmamali` | R-1.7 | Bakiye 500 ile hesap aç | İşlem geçmişi boş | Boş | ✔ |
| EP-26 | `deposit_basarili_successKaydiOlusur` | R-2.6 | Bakiye 100, yatır 50 | 1 kayıt: DEPOSIT, SUCCESS, tutar 50, balanceAfter 150 | Beklendiği gibi | ✔ |
| EP-27 | `deposit_reddedilen_failedKaydiOlusur` | R-2.7 | FROZEN hesaba (bakiye 100) yatır 50 | Reddedilir, 1 kayıt: FAILED, balanceAfter 100 | FAILED kaydı oluşmadı (bkz. H-11) | ✘ (H-11) |
| EP-28 | `withdraw_reddedilen_failedKaydiOlusur` | R-3.8 | Bakiye 100, çek 500 (yetersiz bakiye) | Reddedilir, 1 kayıt: WITHDRAWAL, FAILED | FAILED kaydı oluşmadı (bkz. H-11) | ✘ (H-11) |
| EP-29 | `islemGecmisi_enYeniIlkSirada` | R-9.3 | Sırayla 100 ve 200 yatır | Önce 200, sonra 100 | Beklendiği gibi | ✔ |
| EP-30 | `islemGecmisi_olmayanHesap_reddedilmeli` | R-9.1 | Olmayan hesap no | "Hesap bulunamadı" hatası | Reddedildi | ✔ |
| EP-31 | `interest_standart1000_2_50Faiz` | R-8.2, R-8.3 | STANDARD, bakiye 1.000 | Bakiye 1.002,50 | Beklenenden farklı bakiye (bkz. H-10) | ✘ (H-10) |
| EP-32 | `interest_premium1000_4_17Faiz` | R-8.2, R-8.3 | PREMIUM, bakiye 1.000 | Bakiye 1.004,17 | Beklenenden farklı bakiye (bkz. H-10) | ✘ (H-10) |
| EP-33 | `interest_standart12000_30Faiz` | R-8.2 | STANDARD, bakiye 12.000 | Bakiye 12.030,00 | Bakiye 12.030,00 | ✔ |
| EP-34 | `interest_premium2500_50_10_42Faiz` | R-8.2, R-8.3 | PREMIUM, bakiye 2.500,50 | Bakiye 2.510,92 | Beklenenden farklı bakiye (bkz. H-10) | ✘ (H-10) |
| EP-35 | `interest_sifirBakiye_faizSifir` | R-8.2 | STANDARD, bakiye 0 | Bakiye 0 | Bakiye 0 | ✔ |
| EP-36 | `interest_dondurulmusHesap_reddedilmeli` | R-8.1 | FROZEN hesaba faiz | InvalidAccountStateException, bakiye değişmez | Reddedildi | ✔ |
| EP-37 | `interest_kapaliHesap_reddedilmeli` | R-8.1 | CLOSED hesaba faiz | InvalidAccountStateException | Reddedildi | ✔ |
| EP-38 | `withdraw_basarili_successKaydiOlusur` | R-3.7 | Bakiye 1000, çek 200 | 1 kayıt: WITHDRAWAL, SUCCESS, balanceAfter 800 | Beklendiği gibi | ✔ |
| EP-39 | `interest_basarili_interestKaydiOlusur` | R-8.5 | STANDARD, bakiye 12.000, faiz uygula | 1 kayıt: INTEREST, tutar 30,00 | Beklendiği gibi | ✔ |
| EP-40 | `islemGecmisi_yeniHesap_bosListe` | R-9.4 | Yeni hesap (işlem yok) | Boş liste | Boş liste | ✔ |
| EP-41 | `islemGecmisi_dondurulmusHesapta_sorgulanabilir` | R-9.4 | Bir yatırma sonrası hesabı dondur, geçmişi sorgula | 1 kayıt döner | 1 kayıt döndü | ✔ |
| EP-42 | `deposit_olmayanHesap_reddedilmeli` | R-2.1 | Olmayan hesaba yatır 100 | "Hesap bulunamadı" hatası | Reddedildi | ✔ |
| EP-43 | `deposit_nullTutar_reddedilmeli` | R-2.2 | Tutar null | Reddedilir, bakiye 100 | Reddedildi, bakiye 100 | ✔ |
| EP-44 | `withdraw_olmayanHesap_reddedilmeli` | R-3.1 | Olmayan hesaptan çek 100 | "Hesap bulunamadı" hatası | Reddedildi | ✔ |
| EP-45 | `withdraw_nullTutar_reddedilmeli` | R-3.2 | Tutar null | Reddedilir, bakiye 100 | Reddedildi, bakiye 100 | ✔ |
| EP-46 | `interest_olmayanHesap_reddedilmeli` | §7, API Referansı (404) | Olmayan hesaba faiz | "Hesap bulunamadı" hatası | Reddedildi | ✔ |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Test Metodu | Kural | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|---|---|
| BVA-01 | `deposit_sifirTL_sinirDegeri` | R-2.2 | Yatırma tutarı | 0 | 0,00 | Reddedilir | Kabul edildi | ✘ (H-01) |
| BVA-02 | `deposit_birKurus_minimumGecerli` | R-2.2 | Yatırma tutarı | 0 | 0,01 | Kabul | Kabul | ✔ |
| BVA-03 | `deposit_standartMaksimum_10000TL` | R-2.4 | STANDARD yatırma | 10.000 | 10.000,00 | Kabul | Kabul | ✔ |
| BVA-04 | `deposit_standartMaksimumuAsan_10001TL` | R-2.4 | STANDARD yatırma | 10.000 | 10.001,00 | LimitExceededException | Reddedildi | ✔ |
| BVA-05 | `deposit_standartLimitUstuBirKurus_10000_01TL` | R-2.4 | STANDARD yatırma | 10.000 | 10.000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-06 | `deposit_premiumMaksimum_50000TL` | R-2.4 | PREMIUM yatırma | 50.000 | 50.000,00 | Kabul | Kabul | ✔ |
| BVA-07 | `deposit_premiumLimitUstu_50000_01TL` | R-2.4 | PREMIUM yatırma | 50.000 | 50.000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-08 | `withdraw_tamBakiye_cekilebilmeli` | R-3.4 | Çekim / bakiye | Bakiye | 1000 / bakiye 1000 | Kabul, bakiye 0 | InsufficientBalanceException | ✘ (H-03) |
| BVA-09 | `withdraw_bakiyedenFazla_reddedilmeli` | R-3.4 | Çekim / bakiye | Bakiye | 1000,01 / bakiye 1000 | InsufficientBalanceException, bakiye 1000 | Reddedildi | ✔ |
| BVA-10 | `withdraw_standartGunlukLimit_tam5000` | R-3.5 | Günlük çekim | 5.000 | 5.000,00 | Kabul | Kabul | ✔ |
| BVA-11 | `withdraw_standartGunlukLimitAsimi_5000_01` | R-3.5 | Günlük çekim | 5.000 | 5.000,01 | LimitExceededException | Reddedildi | ✔ |
| BVA-12 | `withdraw_standartGunlukLimit_ikiCekimToplamiAsar` | R-3.5 | Günlük toplam çekim | 5.000 | 3.000 + 2.000 + 0,01 | Üçüncü çekim reddedilir | Reddedildi | ✔ |
| BVA-13 | `createAccount_sifirBaslangicBakiyesi_kabulEdilir` | R-1.4 | Başlangıç bakiyesi | 0 | 0,00 | Hesap açılır, bakiye 0 | Hesap açıldı, bakiye 0 | ✔ |
| BVA-14 | `createAccount_hesapNumarasiFormati_300Hesap` | R-1.5 | Hesap numarası biçimi | 10 hane, ilk hane ≠ 0 | 300 hesap açılıp her numara kontrol edildi | Hepsi `[1-9][0-9]{9}` biçiminde | Hepsi uygun | ✔ |

### 2.3 Karar Tabloları

#### 2.3.1 Transfer (R-4.1, R-4.2, R-4.3, R-4.4, R-4.5, R-4.6)

E = evet (koşul sağlanıyor), H = hayır, - = fark etmez.

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 | K8 | K9 | K10 | K11 | K12 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Tutar > 0 | E | E | E | E | E | E | E | E | H (0) | H (<0) | E | E |
| Kaynak mevcut | E | E | E | E | E | E | E | E | E | E | E | H |
| Hedef mevcut | E | E | E | E | E | E | E | E | E | E | H | E |
| Kaynak ACTIVE | E | H (FROZEN) | E | E | E | E | H (CLOSED) | E | E | E | E | - |
| Hedef ACTIVE | E | E | H (FROZEN) | E | E | E | E | H (CLOSED) | E | E | - | E |
| Kaynak ≠ Hedef | E | E | E | H | E | E | E | E | E | E | E | E |
| Bakiye yeterli | E | E | E | E | H | E (tam bakiye) | H (bakiye 0) | E | E | E | E | - |
| **Eylem: Transfer yapılır** | Evet | Hayır | Hayır | Hayır | Hayır | Evet | Hayır | Hayır | Hayır | Hayır | Hayır | Hayır |
| **Test ID** | KT-01 | KT-02 | KT-03 | KT-04 | KT-05 | KT-06 | KT-07 | KT-19 | KT-12 | KT-18 | KT-13 | KT-17 |
| **Sonuç** | ✔ | ✔ | ✘ (H-06) | ✘ (H-05) | ✔ | ✔ | ✔ | ✘ (H-06) | ✔ | ✔ | ✔ | ✔ |

K7'de kaynak hesabın bakiyesi 0 olduğu için yetersiz bakiye de söz konusudur. Test `InvalidAccountStateException` beklediğinden, geçmesi durum kontrolünün bakiye kontrolünden önce yapıldığını da doğrular.

| Test ID | Test Metodu | Kural |
|---|---|---|
| KT-01 | `transfer_ikisiDeAktif_basarili` | R-4.6 |
| KT-02 | `transfer_kaynakDondurulmus_reddedilmeli` | R-4.3 |
| KT-03 | `transfer_hedefDondurulmus_reddedilmeli` | R-4.3 |
| KT-04 | `transfer_ayniHesap_reddedilmeli` | R-4.4 |
| KT-05 | `transfer_yetersizBakiye_reddedilmeli` | R-4.5 |
| KT-06 | `transfer_tamBakiye_basarili` | R-4.5 |
| KT-07 | `transfer_kaynakKapali_reddedilmeli` | R-4.3 |
| KT-12 | `transfer_sifirTutar_reddedilmeli` | R-4.1 |
| KT-13 | `transfer_mevcutOlmayanHedef_reddedilmeli` | R-4.2 |
| KT-15 | `transfer_basarili_ikiKayitOlusur` (başarılı transferde kaynak ve hedef için TRANSFER/SUCCESS kaydı, doğru balanceAfter: 700 ve 300) | R-4.7 |
| KT-17 | `transfer_olmayanKaynak_reddedilmeli` | R-4.2 |
| KT-18 | `transfer_negatifTutar_reddedilmeli` | R-4.1 |
| KT-19 | `transfer_hedefKapali_reddedilmeli` | R-4.3 |

#### 2.3.2 Limit Kuralları (hesap türü × tutar)

| Test ID | Test Metodu | Kural | Hesap Türü | İşlem | Tutar | Limit | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|---|---|---|
| BVA-03 | `deposit_standartMaksimum_10000TL` | R-2.4 | STANDARD | Yatırma | 10.000,00 | 10.000 | Kabul | Kabul | ✔ |
| BVA-05 | `deposit_standartLimitUstuBirKurus_10000_01TL` | R-2.4 | STANDARD | Yatırma | 10.000,01 | 10.000 | LimitExceededException | Reddedildi | ✔ |
| BVA-06 | `deposit_premiumMaksimum_50000TL` | R-2.4 | PREMIUM | Yatırma | 50.000,00 | 50.000 | Kabul | Kabul | ✔ |
| BVA-07 | `deposit_premiumLimitUstu_50000_01TL` | R-2.4 | PREMIUM | Yatırma | 50.000,01 | 50.000 | LimitExceededException | Reddedildi | ✔ |
| KT-16 | `deposit_premiumLimitiAsmayanStandartLimiti_20000` | R-2.4 | PREMIUM | Yatırma | 20.000,00 | 50.000 | Kabul (STANDARD limitinin üstü) | Kabul | ✔ |
| BVA-10 | `withdraw_standartGunlukLimit_tam5000` | R-3.5 | STANDARD | Çekim | 5.000,00 | 5.000/gün | Kabul | Kabul | ✔ |
| BVA-11 | `withdraw_standartGunlukLimitAsimi_5000_01` | R-3.5 | STANDARD | Çekim | 5.000,01 | 5.000/gün | LimitExceededException | Reddedildi | ✔ |
| BVA-12 | `withdraw_standartGunlukLimit_ikiCekimToplamiAsar` | R-3.5 | STANDARD | Çekim | 3.000 + 2.000 + 0,01 | 5.000/gün | Son çekim reddedilir | Reddedildi | ✔ |
| KT-14 | `withdraw_failedDeneme_gunlukLimitiHarcamaz` | Bölüm 3 | STANDARD | Çekim | Önce 6.000 (reddedilir), sonra 5.000 | 5.000/gün | Başarısız deneme limite dahil değil, 5.000 kabul | Kabul | ✔ |
| KT-11 | `transfer_gunlukCekimLimitineDahilDegil` | R-4.8 | STANDARD | Transfer + çekim | 6.000 transfer, sonra 5.000 çekim | 5.000/gün | Transfer çekim limitine dahil değil, çekim kabul | Kabul | ✔ |
| KT-10 | `withdraw_premiumStandartLimitiAsabilir_6000` | R-3.5 | PREMIUM | Çekim | 6.000,00 | 20.000/gün | Kabul | Kabul | ✔ |
| KT-08 | `withdraw_premiumGunlukLimit_tam20000` | R-3.5 | PREMIUM | Çekim | 20.000,00 (bakiye 30.000) | 20.000/gün | Kabul, bakiye 10.000 | LimitExceededException ("Günlük çekim limiti aşıldı: 20000.0 TL"), bakiye 30.000 kaldı | ✘ (H-09) |
| KT-09 | `withdraw_premiumGunlukLimitAsimi_20000_01` | R-3.5 | PREMIUM | Çekim | 20.000,01 | 20.000/gün | LimitExceededException, bakiye 30.000 | Reddedildi | ✔ |

### 2.4 Durum Geçiş Tablosu (Gereksinimler §4.2)

§4.2 tablosundaki 11 satırın hepsi test edilmiştir (ST-01 … ST-11). ST-12 ve ST-13 olmayan hesap üzerindeki işlemleri sınar.

| Test ID | Test Metodu | Kural | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---|---|---|---|---|---|---|---|
| ST-01 | `hesap_aktiftenDonduruldu` | R-5.2 | ACTIVE | freeze | FROZEN, bakiye değişmez | FROZEN, bakiye 100 | ✔ |
| ST-02 | `hesap_donduruldutanAktife` | R-6.2 | FROZEN | unfreeze | ACTIVE, bakiye değişmez | ACTIVE, bakiye 100 | ✔ |
| ST-03 | `hesap_aktiftenKapali` | R-7.3 | ACTIVE (bakiye 0) | close | CLOSED | CLOSED | ✔ |
| ST-04 | `hesap_aktifHesapBakiyeliKapatilamaz` | R-7.2 | ACTIVE (bakiye 100) | close | ACTIVE, reddedilir | Hesap kapatıldı | ✘ (H-04) |
| ST-05 | `hesap_aktifHesapDondurmayiKaldirmaReddedilir` | R-6.1 | ACTIVE | unfreeze | ACTIVE, reddedilir | Reddedildi | ✔ |
| ST-06 | `hesap_dondurulmusHesapTekrarDondurulamaz` | R-5.1 | FROZEN | freeze | FROZEN, reddedilir | İkinci freeze kabul edildi | ✘ (H-07) |
| ST-07 | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` | R-7.1, R-7.3 | FROZEN (bakiye 0) | close | CLOSED | CLOSED | ✔ |
| ST-08 | `hesap_dondurulmusBakiyeliHesapKapatilamaz` | R-7.2 | FROZEN (bakiye 100) | close | FROZEN, reddedilir | Hesap kapatıldı | ✘ (H-04) |
| ST-09 | `hesap_kapaliHesapYenidenAcilamaz` | R-7.4 | CLOSED | unfreeze | CLOSED, reddedilir | Reddedildi | ✔ |
| ST-10 | `hesap_kapaliHesapDondurulamaz` | R-5.1 | CLOSED | freeze | CLOSED, reddedilir | Reddedildi | ✔ |
| ST-11 | `hesap_kapaliHesapTekrarKapatilamaz` | R-7.1 | CLOSED | close | CLOSED, reddedilir | Reddedildi | ✔ |
| ST-12 | `freeze_olmayanHesap_reddedilmeli` | §7, API Referansı (404) | Hesap yok | freeze | Reddedilir (hesap bulunamadı) | Reddedildi | ✔ |
| ST-13 | `close_olmayanHesap_reddedilmeli` | §7, API Referansı (404) | Hesap yok | close | Reddedilir (hesap bulunamadı) | Reddedildi | ✔ |

### 2.5 Özet

| Teknik | Test sayısı | Başarısız (hata yakalayan) | Yakalanan hata |
|---|---|---|---|
| Denklik sınıfı (EP) | 47 | 9 (EP-02, EP-09, EP-12, EP-13b, EP-27, EP-28, EP-31, EP-32, EP-34) | H-01, H-02, H-08, H-10, H-11 |
| Sınır değer (BVA) | 14 | 2 (BVA-01, BVA-08) | H-01, H-03 |
| Karar tablosu | 19 | 4 (KT-03, KT-04, KT-08, KT-19) | H-05, H-06, H-09 |
| Durum geçişi | 13 | 3 (ST-04, ST-06, ST-08) | H-04, H-07 |
| **Toplam** | **93** | **18** | **11 ayrı hata** |

## 3. Beyaz Kutu Test Sonuçları

Beyaz kutu testleri `AccountServiceWhiteBoxTest` sınıfında, `AccountService` kaynak kodundaki her `if / else` dalı ve her koşul için yazılmıştır (50 test, WB-01 … WB-50). `TransactionService` dalları `AccountService` işlemleri üzerinden çağrıldığı için kara kutu, BDD ve TDD testleriyle de kapsanır, kapsama rakamları tüm testlerin toplamıdır. Kapsama JaCoCo 0.8.12 ile ölçülmüş, `target/site/jacoco/jacoco.csv` dosyası `docs/kapsama/jacoco.csv` olarak repoya kopyalanmıştır. Hedef: `service` paketinde dal kapsamı en az %80.

**Son durum (tüm testler birlikte, `service` paketi):**

Branch Coverage: **%96,4** (54 / 56 dal)
Statement Coverage: **%99,9** (690 / 691 komut), satır kapsamı %99,3 (136 / 137 satır)

Hedef (%80) aşılmıştır.

### 3.1 Kapsamanın aşamalara göre gelişimi

| Aşama | Kapsama (`service` paketi) | Ekran görüntüsü |
|---|---|---|
| Yalnızca kara kutu testleri | Dal kapsamı %97, komut kapsamı %98 | `img/jacoco-karakutu.png` |
| Kara kutu + beyaz kutu testleri (TDD öncesi) | Dal kapsamı %100, komut kapsamı %100 | `img/jacoco-beyazkutu.png` |
| Tüm testler, TDD özelliği (hesap özeti) eklendikten sonra | Dal %96,4, komut %99,9 | `img/jacoco-tum-testler.png` |

![JaCoCo: yalnızca kara kutu testleri](img/jacoco-karakutu.png)

![JaCoCo: kara kutu ve beyaz kutu testleri (TDD öncesi)](img/jacoco-beyazkutu.png)

![JaCoCo: tüm testler (TDD sonrası, son durum)](img/jacoco-tum-testler.png)

### 3.2 Kapsanamayan dallar ve nedenleri

TDD ile eklenen `TransactionService.getSummary` metodundaki 2 dal kapsanmamıştır. TDD'den önce `service` paketi %100 dal kapsamındaydı, düşüş yalnızca bu yeni metottan kaynaklanıyor.

| Metot | Kapsanmayan dal | Satır | Neden |
|---|---|---|---|
| `TransactionService.getSummary` | `if (status != SUCCESS) { continue; }`, koşulun doğru (true) kolu | 59-60 | `FAILED` kayıt servis üzerinden hiç oluşmuyor (**H-11**). TDD testleri yalnızca `SUCCESS` kayıtlarla çalıştı. |
| `TransactionService.getSummary` | `else if (type == WITHDRAWAL)`, koşulun yanlış (false) kolu | 65 | Özet testlerinde yalnızca `DEPOSIT` ve `WITHDRAWAL` kaydı vardı. `TRANSFER` ve `INTEREST` kayıtlı bir hesabın özeti sınanmadı. |

### 3.3 Metot ve dal bazında kapsama

Her testin başındaki yorum (`// WB-xx | ...`) hangi dalı kapsadığını gösterir. 50 testten **39'u geçer**, **11'i** kasıtlı bir hatayı yakaladığı için `@Tag("hata")` ile etiketli ve kırmızıdır (WB-07, 10, 18, 20, 25, 31, 32, 35, 40, 41, 42).

Sütun açıklaması: **✔** dal bir testle kapsandı ve test geçti. **Dal çalıştı, test kırmızı**: koşul koda yazılmış ama yanlış (örneğin `>=` yerine `>`), test yanlış sonucu yakaladı. **Eksik dal / eksik kontrol**: gereksinimin istediği kontrol kodda hiç yok, test bunu kanıtlıyor. `getSummary` (TDD özelliği) bu sınıfta değil, `AccountSummaryTddTest` içinde sınanmıştır.

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|---|---|---|---|
| `createAccount` | `ownerName == null` doğru | WB-01 `createAccount_isimNull_hataFirlatir` | ✔ |
| `createAccount` | `ownerName.isBlank()` doğru | WB-02 `createAccount_isimBosluk_hataFirlatir` | ✔ |
| `createAccount` | Tür koşulları: `!STANDARD.equals` ve `!PREMIUM.equals` ikisi de doğru (geçersiz tür) | WB-03 `createAccount_gecersizTur_hataFirlatir`, WB-04 `createAccount_turNull_hataFirlatir` | ✔ |
| `createAccount` | `!STANDARD.equals` yanlış (STANDARD tür) | WB-05 `createAccount_standartTur_bakiyeVerilmis` | ✔ |
| `createAccount` | `!PREMIUM.equals` yanlış (PREMIUM tür) | WB-06 `createAccount_premiumTur_bakiyeNull` | ✔ |
| `createAccount` | `initialBalance != null` doğru / yanlış | WB-05 / WB-06 | ✔ |
| `createAccount` | Negatif başlangıç bakiyesi kontrolü (kodda yok) | WB-07 `createAccount_negatifBaslangicBakiyesi_eksikDal` | ✘ eksik dal, test kırmızı (H-02) |
| `deposit` | `amount == null` doğru | WB-08 `deposit_tutarNull_hataFirlatir` | ✔ |
| `deposit` | `amount < 0` doğru | WB-09 `deposit_negatifTutar_hataFirlatir` | ✔ |
| `deposit` | `amount < 0` yanlış (geçerli tutar) | WB-11 `deposit_standartHesap_gecerliTutar` | ✔ |
| `deposit` | Sıfır tutar (koşul `< 0` yazılmış, `<= 0` olmalı) | WB-10 `deposit_sifirTutar_hataFirlatmali` | Dal çalıştı, test kırmızı (H-01) |
| `requireActive` (deposit) | Durum `!= ACTIVE` doğru | WB-14 `deposit_dondurulmusHesap_hataFirlatir` | ✔ |
| `requireActive` (deposit) | Durum `!= ACTIVE` yanlış | WB-11 `deposit_standartHesap_gecerliTutar` | ✔ |
| `checkDepositLimit` | Limit seçimi: STANDARD kolu | WB-11, WB-13 | ✔ |
| `checkDepositLimit` | Limit seçimi: PREMIUM kolu | WB-12 `deposit_premiumHesap_standartLimitiAsanTutar` | ✔ |
| `checkDepositLimit` | `amount > limit` doğru | WB-13 `deposit_standartLimitAsimi_hataFirlatir` | ✔ |
| `checkDepositLimit` | `amount > limit` yanlış | WB-11, WB-12 | ✔ |
| `withdraw` | `amount == null` doğru | WB-15 `withdraw_tutarNull_hataFirlatir` | ✔ |
| `withdraw` | `amount <= 0` doğru | WB-16 `withdraw_sifirTutar_hataFirlatir` | ✔ |
| `withdraw` | Durum kontrolü (`requireActive` çağrısı kodda yok) | WB-20 `withdraw_dondurulmusHesap_hataFirlatmali` | ✘ eksik kontrol, test kırmızı (H-08) |
| `ensureSufficientBalance` | `amount >= bakiye` doğru (tutar bakiyeden büyük) | WB-17 `withdraw_bakiyedenFazlaTutar_hataFirlatir` | ✔ |
| `ensureSufficientBalance` | `amount >= bakiye` yanlış | WB-19 `withdraw_gecerliTutar_bakiyeDuser` | ✔ |
| `ensureSufficientBalance` | Tam bakiye çekimi (koşul `>=` yazılmış, `>` olmalı) | WB-18 `withdraw_tamBakiye_cekilebilmeli` | Dal çalıştı, test kırmızı (H-03) |
| `checkDailyWithdrawalLimit` | STANDARD kolu: `toplam > 5.000` doğru | WB-21 `withdraw_standartLimitAsimi_hataFirlatir`, WB-22 `withdraw_gunlukLimitKontrol_standart` | ✔ |
| `checkDailyWithdrawalLimit` | STANDARD kolu: `toplam > 5.000` yanlış (tam 5.000 dahil) | WB-19, WB-22 | ✔ |
| `checkDailyWithdrawalLimit` | PREMIUM kolu: `toplam >= 20.000` doğru | WB-23 `withdraw_premiumLimitAsimi_hataFirlatir` | ✔ |
| `checkDailyWithdrawalLimit` | PREMIUM kolu: `toplam >= 20.000` yanlış | WB-24 `withdraw_premiumLimitAltinda_basarili` | ✔ |
| `checkDailyWithdrawalLimit` | PREMIUM kolu, tam 20.000 (koşul `>=` yazılmış, `>` olmalı) | WB-25 `withdraw_gunlukLimitKontrol_premium` | Dal çalıştı, test kırmızı (H-09) |
| `transfer` | `amount == null` doğru | WB-26 `transfer_tutarNull_hataFirlatir` | ✔ |
| `transfer` | `amount <= 0` doğru | WB-27 `transfer_sifirTutar_hataFirlatir` | ✔ |
| `transfer` | Kaynak bakiye `< amount` doğru | WB-28 `transfer_yetersizBakiye_hataFirlatir` | ✔ |
| `transfer` | Kaynak bakiye `< amount` yanlış, tüm kontroller geçer | WB-29 `transfer_basarili_ikiBakiyeDegisir` | ✔ |
| `transfer` | Kaynak == hedef kontrolü (kodda yok) | WB-32 `transfer_ayniHesap_hataFirlatmali` | ✘ eksik dal, test kırmızı (H-05) |
| `validateTransferParties` | Kaynak durumu `!= ACTIVE` doğru | WB-30 `transfer_kaynakDondurulmus_hataFirlatir` | ✔ |
| `validateTransferParties` | Kaynak durumu `!= ACTIVE` yanlış | WB-29 | ✔ |
| `validateTransferParties` | Hedef durum kontrolü (kodda yok, `target` kullanılmıyor) | WB-31 `transfer_hedefDondurulmus_hataFirlatmali` | ✘ eksik kontrol, test kırmızı (H-06) |
| `freezeAccount` | Durum `== CLOSED` doğru | WB-33 `freeze_kapaliHesap_hataFirlatir` | ✔ |
| `freezeAccount` | Durum `== CLOSED` yanlış | WB-34 `freeze_aktifHesap_dondurulur` | ✔ |
| `freezeAccount` | FROZEN hesabı tekrar dondurma kontrolü (kodda yok) | WB-35 `freeze_zatenDondurulmus_hataFirlatmali` | ✘ eksik dal, test kırmızı (H-07) |
| `unfreezeAccount` | Durum `!= FROZEN` doğru | WB-36 `unfreeze_aktifHesap_hataFirlatir` | ✔ |
| `unfreezeAccount` | Durum `!= FROZEN` yanlış | WB-37 `unfreeze_dondurulmusHesap_aktifOlur` | ✔ |
| `closeAccount` | Durum `== CLOSED` doğru | WB-38 `close_kapaliHesap_hataFirlatir` | ✔ |
| `closeAccount` | Durum `== CLOSED` yanlış | WB-39 `close_sifirBakiyeliHesap_kapanir` | ✔ |
| `closeAccount` | Bakiye `== 0` kontrolü (kodda yok) | WB-40 `close_bakiyeliHesap_hataFirlatmali` | ✘ eksik dal, test kırmızı (H-04) |
| `calculateInterest` | `requireActive`: durum `!= ACTIVE` doğru | WB-45 `calculateInterest_dondurulmusHesap_hataFirlatir` | ✔ |
| `calculateInterest` | Oran seçimi: STANDARD kolu (%3) | WB-41, WB-43 `calculateInterest_standart12000_oranUcYuzde` | WB-43 ✔, WB-41 kırmızı (H-10) |
| `calculateInterest` | Oran seçimi: PREMIUM kolu (%5) | WB-42, WB-44 `calculateInterest_premium12000_oranBesYuzde` | WB-44 ✔, WB-42 kırmızı (H-10) |
| `calculateInterest` | Kuruşlu bakiyede faiz hesabı (`longValue()` kuruşları atıyor) | WB-41 `calculateInterest_standartHesap_dogruFaiz`, WB-42 `calculateInterest_premiumHesap_dogruFaiz` | Dal çalıştı, test kırmızı (H-10) |
| `findAccount` | `Optional` dolu / boş | WB-46 `findAccount_varOlanHesap_doluDoner` / WB-47 `findAccount_olmayanHesap_bosDoner` | ✔ |
| `getAccount` | `orElseThrow` dalı (olmayan hesap) | WB-48 `getAccount_olmayanHesap_hataFirlatir` | ✔ |
| `getAllAccounts` | Hesap listesi | WB-49 `getAllAccounts_olusturulanHesapListedeVar` | ✔ |
| `getTransactionHistory` | Olmayan hesapta `getAccount` çağrısı | WB-50 `getTransactionHistory_olmayanHesap_hataFirlatir` | ✔ |

## 4. TDD Uygulaması

**Seçilen özellik:** Hesap özeti, `GET /api/accounts/{no}/summary`.

**Neden bu özellik:** Yeni bir uç nokta olduğu için `src/main` altındaki mevcut kodun davranışına dokunmuyor, kasıtlı hatalar düzeltilmedi. Gereken sorgu (`TransactionRepository`) zaten vardı. Kırmızı, yeşil ve yeniden düzenleme adımları net ayrıştı.

**Özelliğin kuralları (tasarım kararları):**

| Kural | Açıklama |
|---|---|
| Toplam yatırılan | Yalnızca `SUCCESS` durumundaki `DEPOSIT` kayıtlarının tutarları toplamı (`totalDeposited`) |
| Toplam çekilen | Yalnızca `SUCCESS` durumundaki `WITHDRAWAL` kayıtlarının tutarları toplamı (`totalWithdrawn`) |
| İşlem sayısı | Yukarıdaki iki türün `SUCCESS` kayıtlarının sayısı (`transactionCount`) |
| Sayılmayanlar | `TRANSFER`, `INTEREST` ve `FAILED` kayıtlar özete dahil edilmez |
| İşlemsiz hesap | `0.0`, `0.0`, `0` döner |
| Olmayan hesap | Mevcut `getAccount` kontrolü sayesinde hesap bulunamadı hatası döner |

Örnek yanıt (yeni hesaba 1.000 TL ve 500 TL yatırma, ardından 300 TL çekme sonrası):

```json
{ "totalDeposited": 1500.0, "totalWithdrawn": 300.0, "transactionCount": 3 }
```

**Testler** (`src/test/java/tr/edu/sakarya/bil002/integration/AccountSummaryTddTest.java`):

| Test | Senaryo | Beklenen |
|---|---|---|
| `summary_yatirmaVeCekmeSonrasi_toplamlarDogruDonmeli` | Yeni hesap, 1.000 TL ve 500 TL yatır, 300 TL çek | 200, toplam yatırılan 1500, toplam çekilen 300, işlem sayısı 3 |
| `summary_islemsizYeniHesap_sifirDonmeli` | İşlem yapılmamış yeni hesap | 200, 0, 0, 0 |

### 4.1 Kırmızı, Yeşil ve Yeniden Düzenleme Commit'leri

| Aşama | Commit | Mesaj | Değişen dosyalar | Sonuç |
|---|---|---|---|---|
| Kırmızı (Red) | `60910b1` | `test(red): hesap ozeti icin basarisiz test` | `AccountSummaryTddTest.java` (yeni, 69 satır) | 2 test başarısız (404) |
| Yeşil (Green) | `f6b57eb` | `feat(green): hesap ozeti endpointi eklendi` | `AccountSummary.java` (yeni), `AccountService.java`, `AccountController.java` (3 dosya, 32 satır ekleme) | 2 test geçti |
| Yeniden düzenleme (Refactor) | `8df92b5` | `refactor: ozet hesaplamasi TransactionService'e tasindi` | `AccountService.java`, `TransactionService.java` (23 satır ekleme, 17 silme) | Tüm testler yeşil |

Commit geçmişi `git log --oneline` ile doğrulanabilir (en yeniden eskiye):

```
8df92b5 refactor: ozet hesaplamasi TransactionService'e tasindi
f6b57eb feat(green): hesap ozeti endpointi eklendi
60910b1 test(red): hesap ozeti icin basarisiz test
```

### 4.2 Kırmızı adım: başarısız test çıktısı

Özellik henüz yokken `mvn test -Dtest=AccountSummaryTddTest` çalıştırıldı:

```
[ERROR] Tests run: 2, Failures: 2, Errors: 0, Skipped: 0 -- in tr.edu.sakarya.bil002.integration.AccountSummaryTddTest
[ERROR] AccountSummaryTddTest.summary_islemsizYeniHesap_sifirDonmeli:47 Status expected:<200> but was:<404>
[ERROR] AccountSummaryTddTest.summary_yatirmaVeCekmeSonrasi_toplamlarDogruDonmeli:36 Status expected:<200> but was:<404>
[ERROR] BUILD FAILURE
```

Uygulama günlüğünde de `İstek reddedildi [404] /api/accounts/.../summary -> No static resource api/accounts/.../summary.` satırı görüldü. Yani test derleme hatasıyla değil, doğru nedenle (uç nokta yok) kırmızıdır. Hesap açma, yatırma ve çekme adımları geçti, yalnızca `/summary` isteğinde düştü.

### 4.3 Yeşil adım: en az kodla testleri geçirmek

`src/main` altına yalnızca ekleme yapıldı, mevcut hiçbir satır değiştirilmedi:

- `dto/AccountSummary.java`: `public record AccountSummary(double totalDeposited, double totalWithdrawn, long transactionCount)`
- `AccountService.getSummary(String)`: `getAccount` ile hesabı doğrular, işlem geçmişini gezip toplamları hesaplar.
- `AccountController`: `@GetMapping("/{accountNumber}/summary")` ile yeni uç nokta.

Sonuç: `AccountSummaryTddTest` içinde `Tests run: 2, Failures: 0`, tüm etiketsiz set 121 test, 0 hata, `BUILD SUCCESS`. `mvn checkstyle:check` sırasında yeni dosyada `NewlineAtEndOfFile` ihlali çıktı, dosyanın sonuna satır sonu eklenerek düzeltildi ve Checkstyle temizlendi.

### 4.4 Yeniden düzenleme adımı

Toplam hesaplama işlem kayıtlarını ilgilendirdiği için `AccountService`'ten `TransactionService`'e taşındı. Davranış değişmedi:

```java
// AccountService
@Transactional(readOnly = true)
public AccountSummary getSummary(String accountNumber) {
    getAccount(accountNumber);
    return transactionService.getSummary(accountNumber);
}

// TransactionService
@Transactional(readOnly = true)
public AccountSummary getSummary(String accountNumber) {
    double deposited = 0.0;
    double withdrawn = 0.0;
    long count = 0;
    for (Transaction transaction : getHistory(accountNumber)) {
        if (transaction.getStatus() != TransactionStatus.SUCCESS) {
            continue;
        }
        if (transaction.getType() == TransactionType.DEPOSIT) {
            deposited += transaction.getAmount();
            count++;
        } else if (transaction.getType() == TransactionType.WITHDRAWAL) {
            withdrawn += transaction.getAmount();
            count++;
        }
    }
    return new AccountSummary(deposited, withdrawn, count);
}
```

`AccountService`'te artık kullanılmayan `TransactionStatus` import'u kaldırıldı. Sonuç: `mvn test -DexcludedGroups=hata` 121 test, 0 hata, `mvn checkstyle:check` temiz.

**Not:** Üç commit birlikte GitHub'a gönderildi, böylece kırmızı commit CI'ı kırmızıya düşürmedi. Mevcut kasıtlı hatalar bu bölümde düzeltilmemiştir.

## 5. BDD Senaryoları

Senaryolar `src/test/resources/features/` altında, adım tanımları `src/test/java/tr/edu/sakarya/bil002/bdd/` paketindedir. Örnek dosya (`ornek_senaryo.feature`) dışında **5 feature dosyası**, toplam **30 senaryo tanımı** yazılmıştır. Scenario Outline satırları ayrı ayrı çalıştığı için bunlar **50 test** olarak koşar: **36'sı geçer**, **14'ü** kasıtlı bir hatayı yakaladığı için `@hata` ile etiketlidir ve kırmızıdır.

Senaryolar iş diliyle yazılmıştır ("hesaptan 400 TL çekilir"). Her feature dosyasının kendi adım sınıfı vardır. Aynı adım cümlesi iki sınıfta tanımlanmamıştır.

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|---|---|---|---|
| `para_cekme.feature` | 7 tanım (9 çalışan satır) | Geçerli çekim, tam bakiye çekimi, yetersiz bakiye, dondurulmuş hesap, FAILED kaydı, geçersiz tutar (Outline), günlük limit (Outline) | 5 ✔, 4 ✘ (H-03, H-08, H-11, H-09) |
| `transfer.feature` | 9 tanım (10 çalışan satır) | Geçerli transfer, tam bakiye, yetersiz bakiye, aynı hesap, dondurulmuş kaynak ve hedef, olmayan hesap, günlük limite dahil olmama, geçersiz tutar (Outline) | 8 ✔, 2 ✘ (H-05, H-06) |
| `hesap_durumu.feature` | 3 tanım (12 çalışan satır) | Durum geçişleri: geçerli geçişler (Outline), reddedilen geçişler (Outline), dondurma ve çözmenin bakiyeyi değiştirmemesi | 9 ✔, 3 ✘ (H-07, H-04) |
| `faiz.feature` | 3 tanım (7 çalışan satır) | Aylık faiz hesabı (Outline), INTEREST kaydı, dondurulmuş hesaba faiz | 4 ✔, 3 ✘ (H-10) |
| `hesap_acma.feature` | 8 tanım (12 çalışan satır) | Geçerli açılış (Outline), bakiyesiz açılış, numara biçimi, işlem kaydı olmaması, boş ad, boşluk ad, geçersiz tür (Outline), negatif bakiye (Outline) | 10 ✔, 2 ✘ (H-02) |
| **Toplam** | **30 tanım (50 çalışan satır)** | | **36 ✔, 14 ✘** |

### 5.1 Hata yakalayan senaryolar (`@hata`)

| Feature | Senaryo / Examples satırı | Kural | Beklenen | Gerçekleşen | Hata |
|---|---|---|---|---|---|
| `para_cekme` | Bakiyenin tamamı çekilebilmeli | R-3.4 | Çekim başarılı, bakiye 0 | Çekim sırasında yetersiz bakiye hatası | H-03 |
| `para_cekme` | Dondurulmuş hesaptan çekim reddedilmeli | R-3.3 | Reddedilir | Çekim kabul edildi | H-08 |
| `para_cekme` | Reddedilen çekim FAILED olarak kaydedilmeli | R-3.8 | WITHDRAWAL / FAILED kaydı | Kayıt oluşmadı | H-11 |
| `para_cekme` | Günlük limit, PREMIUM 20000 satırı | R-3.5 | Çekim başarılı, kalan 10.000 | Çekim sırasında limit hatası | H-09 |
| `transfer` | Aynı hesaba transfer reddedilmeli | R-4.4 | Reddedilir | Transfer kabul edildi | H-05 |
| `transfer` | Dondurulmuş hesaba transfer reddedilmeli | R-4.3 | Reddedilir | Transfer kabul edildi | H-06 |
| `hesap_durumu` | FROZEN hesapta DONDUR | R-5.1 | Reddedilir | Kabul edildi | H-07 |
| `hesap_durumu` | Bakiyeli ACTIVE hesapta KAPAT | R-7.2 | Reddedilir | Hesap kapandı | H-04 |
| `hesap_durumu` | Bakiyeli FROZEN hesapta KAPAT | R-7.2 | Reddedilir | Hesap kapandı | H-04 |
| `faiz` | STANDARD 1000 TL satırı | R-8.3 | 1002.50 | Beklenenden farklı bakiye | H-10 |
| `faiz` | PREMIUM 1000 TL satırı | R-8.3 | 1004.17 | Beklenenden farklı bakiye | H-10 |
| `faiz` | PREMIUM 2500.50 TL satırı | R-8.3 | 2510.92 | Beklenenden farklı bakiye | H-10 |
| `hesap_acma` | Negatif başlangıç bakiyesi, -0.01 satırı | R-1.4 | Reddedilir | Hesap açıldı | H-02 |
| `hesap_acma` | Negatif başlangıç bakiyesi, -100.00 satırı | R-1.4 | Reddedilir | Hesap açıldı | H-02 |

### 5.2 Kullanılan Cucumber özellikleri

- **Scenario Outline + Examples:** Geçersiz tutarlar, durum geçişleri, faiz tablosu, hesap türleri ve negatif bakiyeler tablolarla verilmiştir.
- **Examples bloğuna etiket:** Aynı Outline içinde geçen ve kırmızı olan satırlar ayrı Examples bloklarına bölünüp yalnızca hata yakalayan blok `@hata` ile etiketlenmiştir (`faiz.feature`, `hesap_durumu.feature`, `para_cekme.feature`). Böylece aynı tablonun geçen satırları CI'da zorunlu kalır.
- **Adım tanımı çakışmalarından kaçınma:** `{int}` ve `{double}` ifadeleri aynı metni yakalayabildiği için her sınıfın cümle kalıpları bilerek farklı kurulmuştur.

### 5.3 Çalıştırma

```
mvn test -DexcludedGroups=hata   → 36 etiketsiz BDD testi (örnek dosyanın 2 senaryosu ayrıca) geçer (genel toplamda 196 test, 0 hata)
mvn test -Dgroups=hata           → 14 BDD testi kırmızı olur (genel toplamda 52 test)
```

## 6. Entegrasyon ve API Testleri

Testler `MockMvc` ile HTTP katmanından H2 veritabanına kadar uçtan uca çalışır. Hem HTTP durum kodu hem JSON gövdesi (`jsonPath`) doğrulanmıştır. Her test kendi hesabını açar. Beklenen kodlar `docs/API.md` ve `GEREKSINIMLER.md` §7 belgelerinden alınmıştır.

- `src/test/java/tr/edu/sakarya/bil002/integration/AccountControllerIntegrationTest.java` (39 test)
- `src/test/java/tr/edu/sakarya/bil002/integration/TransactionControllerIntegrationTest.java` (12 test)

Toplam **51 test**: **42'si geçer**, **9'u** kasıtlı bir hatayı yakaladığı için `@Tag("hata")` ile etiketlidir ve kırmızıdır.

### 6.1 Endpoint kapsamı

12 endpoint'in hepsi için en az bir başarılı ve (tanımlı olduğu yerde) bir hatalı istek testi vardır.

| Endpoint | Başarılı istek testleri | Hatalı istek testleri |
|---|---|---|
| `POST /api/accounts` | API-01, 02 | API-03, 04, 05, 06 |
| `GET /api/accounts` | API-07 | (API.md'de hata kodu tanımlı değil) |
| `GET /api/accounts/{no}` | API-08 | API-09 |
| `POST /api/accounts/{no}/deposit` | API-10 | API-11 … 16 |
| `POST /api/accounts/{no}/withdraw` | API-17, 18 | API-19 … 22 |
| `POST /api/accounts/{no}/freeze` | API-23 | API-24, 25, 26 |
| `POST /api/accounts/{no}/unfreeze` | API-27 | API-28, 29 |
| `POST /api/accounts/{no}/close` | API-30 | API-31, 32, 33 |
| `POST /api/accounts/{no}/interest` | API-34 | API-35, 36 |
| `GET /api/accounts/{no}/transactions` | API-37, 38 | API-39 |
| `POST /api/transactions/transfer` | API-40, 41 | API-42 … 48 |
| `GET /api/transactions/{no}` | API-49, 50 | API-51 |

### 6.2 Test vakaları

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---|---|---|---|---|---|
| API-01 | `createAccount_gecerliIstek_201Donmeli` | POST /api/accounts | 201 | 201 | ✔ |
| API-02 | `createAccount_bakiyesiz_sifirBakiyeli201Donmeli` | POST /api/accounts | 201 (bakiye 0) | 201 | ✔ |
| API-03 | `createAccount_bosAd_400Donmeli` | POST /api/accounts | 400 | 400 | ✔ |
| API-04 | `createAccount_gecersizTur_400Donmeli` | POST /api/accounts | 400 | 400 | ✔ |
| API-05 | `createAccount_negatifBakiye_400Donmeli` | POST /api/accounts | 400 | 201 | ✘ (H-02) |
| API-06 | `createAccount_bozukJson_400Donmeli` | POST /api/accounts | 400 | 400 | ✔ |
| API-07 | `getAllAccounts_acilanHesapListedeOlmali` | GET /api/accounts | 200 | 200 | ✔ |
| API-08 | `getAccount_mevcutHesap_200Donmeli` | GET /api/accounts/{no} | 200 | 200 | ✔ |
| API-09 | `getAccount_bulunamayan_404Donmeli` | GET /api/accounts/{no} | 404 | 200 | ✘ (H-12) |
| API-10 | `deposit_aktifHesap_200Donmeli` | POST .../deposit | 200 (bakiye 600) | 200 | ✔ |
| API-11 | `deposit_sifirTutar_400Donmeli` | POST .../deposit | 400 | 200 | ✘ (H-01) |
| API-12 | `deposit_negatifTutar_400Donmeli` | POST .../deposit | 400 | 400 | ✔ |
| API-13 | `deposit_tutarEksik_400Donmeli` | POST .../deposit | 400 | 400 | ✔ |
| API-14 | `deposit_olmayanHesap_404Donmeli` | POST .../deposit | 404 | 404 | ✔ |
| API-15 | `deposit_dondurulmusHesap_409Donmeli` | POST .../deposit | 409 | 409 | ✔ |
| API-16 | `deposit_limitAsildi_422Donmeli` | POST .../deposit | 422 | 422 | ✔ |
| API-17 | `withdraw_aktifHesap_200Donmeli` | POST .../withdraw | 200 (bakiye 700) | 200 | ✔ |
| API-18 | `withdraw_bakiyeninTamami_200Donmeli` | POST .../withdraw | 200 (bakiye 0) | 422 | ✘ (H-03) |
| API-19 | `withdraw_yetersizBakiye_422Donmeli` | POST .../withdraw | 422 | 422 | ✔ |
| API-20 | `withdraw_sifirTutar_400Donmeli` | POST .../withdraw | 400 | 400 | ✔ |
| API-21 | `withdraw_olmayanHesap_404Donmeli` | POST .../withdraw | 404 | 404 | ✔ |
| API-22 | `withdraw_dondurulmusHesap_409Donmeli` | POST .../withdraw | 409 | 200 | ✘ (H-08) |
| API-23 | `freeze_aktifHesap_200Donmeli` | POST .../freeze | 200 (FROZEN) | 200 | ✔ |
| API-24 | `freeze_zatenDondurulmusHesap_409Donmeli` | POST .../freeze | 409 | 200 | ✘ (H-07) |
| API-25 | `freeze_kapaliHesap_409Donmeli` | POST .../freeze | 409 | 409 | ✔ |
| API-26 | `freeze_olmayanHesap_404Donmeli` | POST .../freeze | 404 | 404 | ✔ |
| API-27 | `unfreeze_dondurulmusHesap_200Donmeli` | POST .../unfreeze | 200 (ACTIVE) | 200 | ✔ |
| API-28 | `unfreeze_aktifHesap_409Donmeli` | POST .../unfreeze | 409 | 409 | ✔ |
| API-29 | `unfreeze_olmayanHesap_404Donmeli` | POST .../unfreeze | 404 | 404 | ✔ |
| API-30 | `close_bakiyesizHesap_200Donmeli` | POST .../close | 200 (CLOSED) | 200 | ✔ |
| API-31 | `close_bakiyeliHesap_409Donmeli` | POST .../close | 409 | 200 | ✘ (H-04) |
| API-32 | `close_zatenKapaliHesap_409Donmeli` | POST .../close | 409 | 409 | ✔ |
| API-33 | `close_olmayanHesap_404Donmeli` | POST .../close | 404 | 404 | ✔ |
| API-34 | `interest_aktifHesap_200Donmeli` | POST .../interest | 200 (12.000 TL için 12.030) | 200 | ✔ |
| API-35 | `interest_dondurulmusHesap_409Donmeli` | POST .../interest | 409 | 409 | ✔ |
| API-36 | `interest_olmayanHesap_404Donmeli` | POST .../interest | 404 | 404 | ✔ |
| API-37 | `transactions_islemlerEnYenidenEskiyeSiralanmali` | GET .../transactions | 200 (en yeni ilk sırada) | 200 | ✔ |
| API-38 | `transactions_islemsizHesap_bosListeDonmeli` | GET .../transactions | 200 (boş liste) | 200 | ✔ |
| API-39 | `transactions_olmayanHesap_404Donmeli` | GET .../transactions | 404 | 404 | ✔ |
| API-40 | `transfer_gecerliIstek_200Donmeli` | POST /api/transactions/transfer | 200 | 200 | ✔ |
| API-41 | `transfer_bakiyeninTamami_200Donmeli` | POST /api/transactions/transfer | 200 | 200 | ✔ |
| API-42 | `transfer_sifirTutar_400Donmeli` | POST /api/transactions/transfer | 400 | 400 | ✔ |
| API-43 | `transfer_eksikAlan_400Donmeli` | POST /api/transactions/transfer | 400 | 400 | ✔ |
| API-44 | `transfer_ayniHesap_400Donmeli` | POST /api/transactions/transfer | 400 | 200 | ✘ (H-05) |
| API-45 | `transfer_olmayanHesap_404Donmeli` | POST /api/transactions/transfer | 404 | 404 | ✔ |
| API-46 | `transfer_dondurulmusKaynak_409Donmeli` | POST /api/transactions/transfer | 409 | 409 | ✔ |
| API-47 | `transfer_dondurulmusHedef_409Donmeli` | POST /api/transactions/transfer | 409 | 200 | ✘ (H-06) |
| API-48 | `transfer_yetersizBakiye_422Donmeli` | POST /api/transactions/transfer | 422 | 422 | ✔ |
| API-49 | `history_transferSonrasiHerIkiHesaptaKayitOlmali` | GET /api/transactions/{no} | 200 (iki hesapta birer TRANSFER kaydı) | 200 | ✔ |
| API-50 | `history_islemsizHesap_bosListeDonmeli` | GET /api/transactions/{no} | 200 (boş liste) | 200 | ✔ |
| API-51 | `history_olmayanHesap_404Donmeli` | GET /api/transactions/{no} | 404 | 404 | ✔ |

### 6.3 Yalnızca HTTP katmanında görülen bulgu

API-09: `AccountController.getAccount` içinde hesap bulunamayınca `ResponseEntity.ok(null)` dönülüyor. Servis katmanı testleriyle (kara kutu, beyaz kutu) bu hata görünmez, çünkü servis `Optional` döndürür. Yalnızca HTTP kodu doğrulandığında ortaya çıkar. Bu bulgu **H-12** olarak Bölüm 9'a eklenmiştir.

### 6.4 Postman

Koleksiyon: `docs/postman/bankaccount.postman_collection.json`. 12 istek içerir ve her istekte `pm.test` ile durum kodu ve gövde doğrulanır. İsteklerin sırası bir kullanıcı akışını izler: hesap aç, listele, getir, para yatır, para çek, dondur, aktifleştir, faiz uygula, işlem geçmişi, ikinci hesapla transfer.

İki ortam tanımlıdır: `BIL002-Yerel` (`http://localhost:8080`) ve `BIL002-Canli` (canlı servis adresi). Canlı servis adresindeki kimlik bilgisi repoya konulmamıştır, raporda `<token>` olarak gösterilir.

Koleksiyon, `BIL002-Canli` ortamıyla Postman Runner'da çalıştırıldı:

| Ortam | Tekrar | Süre | Test sayısı | Geçen | Başarısız | Hata | Ort. yanıt süresi |
|---|---|---|---|---|---|---|---|
| BIL002-Canli | 1 | 3 sn 263 ms | 28 | 28 | 0 | 0 | 222 ms |

![Postman Runner: canlı serviste 28 testin hepsi geçti](img/canli-28-test.png)

Normal akışın hepsi gereksinimlere uygun çalıştı. Hatalar normal akışta değil, aşağıdaki keşif isteklerinde görüldü.

### 6.5 Canlı Servis Kabul ve Keşif Testi

Canlı servise yalnızca API üzerinden erişilerek (`https://lab.mykucukkara.com/s/<token>`), Gereksinimler belgesindeki kurallara uyup uymadığı denendi. Postman'de üç keşif isteği ayrıca çalıştırıldı:

| # | İstek | Kural | Beklenen | Gerçekleşen | Rapor kaydı |
|---|---|---|---|---|---|
| 1 | `GET /api/accounts/0000000000` (olmayan hesap; `9999999999` ile de denendi) | R-10.2 | 404 | **200 OK**, boş gövde | H-12 |
| 2 | `POST /api/accounts` ile `initialBalance: -500` | R-1.4 | 400 | **201 Created**, hesap ACTIVE olarak açıldı | H-02 |
| 3 | `POST /api/accounts/{no}/withdraw` ile tutar = bakiye | R-3.4 | 200, bakiye 0 | **422**, "Yetersiz bakiye" | H-03 |

![Canlı servis: olmayan hesap sorgusu 404 yerine 200 döndü, test FAILED (H-12)](img/canli-h12-404.png)

![Canlı servis: negatif başlangıç bakiyesiyle hesap 201 Created ile açıldı (H-02)](img/canli-negatif-bakiye.png)

Bu üç davranış yerelde kara kutu ve entegrasyon testleriyle zaten bulunmuştu (H-02, H-03, H-12). Canlı servis, yerel kaynak koddaki davranışla aynı sonucu verdi. Canlı servis testinde yeni bir hata çıkmadı. Canlıya özgü yeni hatalar yalnızca eşzamanlı yük altında görüldü (Bölüm 7, **H-13** ve **H-14**).

## 7. Performans Testi Sonuçları

**Araç ve çalıştırma:** Apache JMeter 5.6.3, komut satırından (non-GUI) çalıştırıldı. Yük, canlı servise yönlendirildi (`https` / `lab.mykucukkara.com` / 443). Test planı `performans/bankaccount-yuk-testi.jmx`, sonuçlar `performans/sonuclar/` altındadır (`sonuc.csv` ve `html/index.html`). `sonuc.csv` içindeki canlı servis adresinde yer alan kişiye özel anahtar (token) paylaşılmaması gereken bilgi olduğu için `<token>` ile değiştirilmiştir.

```
jmeter -n -t performans/bankaccount-yuk-testi.jmx -Jtoken=<token> -l performans/sonuclar/sonuc.csv -e -o performans/sonuclar/html
```

**Test planı:**

| Bölüm | İçerik |
|---|---|
| `setUp` | Test hesaplarını oluşturur: A (bakiye 1.000, yatırma testi), C ve D (her biri 100.000, transfer testi). Yatırma sayacını sıfırlar. |
| Senaryo 1 | **50 eşzamanlı kullanıcı, 60 sn:** her biri A hesabına 1 TL yatırır ve bakiye sorgular. |
| Senaryo 2 | **20 eşzamanlı kullanıcı, 30 sn:** C ile D hesapları arasında eşzamanlı 1 TL transfer (C→D ve D→C). |
| `tearDown` | Tutarlılık kontrolleri (JSR223 Groovy): A bakiyesi = 1.000 + başarılı yatırma sayısı mı? C + D toplamı 200.000 mi? |

Senaryolar sırayla çalıştı. Toplam 5.532 istek gönderildi, test yaklaşık 1,5 dakika sürdü.

### 7.1 Sonuçlar

| Senaryo | Kullanıcı Sayısı | İstek | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---|---|---|---|---|---|
| S1: Para yatırma (1 TL) | 50 | 2.166 | 134,98 | 173 | 36,36 | 0,00 |
| S1: Bakiye sorgulama | 50 | 2.137 | 127,53 | 156 | 36,37 | 0,00 |
| S2: Transfer C→D (1 TL) | 20 | 616 | 145,28 | 202 | 20,67 | 2,60 |
| S2: Transfer D→C (1 TL) | 20 | 606 | 140,26 | 182 | 20,80 | 4,79 |
| **Tümü** | 50 / 20 | **5.532** | **133,97** | **169** | **59,64** | **0,85** |

Diğer yüzdelikler (ms): toplamda medyan 121, 95p 222, 99p 314, en yüksek 910. Transfer isteklerinde 99p yaklaşık 612 ve 621, en yüksek 772 ve 780. Toplam hata sayısı 47'dir: 16 + 29 = 45 transfer isteği (HTTP 500) ve 2 tutarlılık kontrolü (aşağıda).

![JMeter: istek özeti (başarılı / başarısız oranı)](img/jmeter-ozet.png)

![JMeter: Statistics tablosu](img/jmeter-istatistik.png)

![JMeter: Response Times Over Time grafiği](img/jmeter-yanit-suresi.png)

### 7.2 Bakiye tutarlılığı kontrolleri

| Kontrol | Beklenen | Gerçekleşen | Fark | Sonuç |
|---|---|---|---|---|
| A bakiyesi (1.000 + 2.166 yatırma × 1 TL) | 3.166,0 | 2.797,0 | −369 TL | ✘ |
| C + D toplamı (transfer toplamı değiştirmemeli) | 200.000,0 | 199.992,0 | −8 TL | ✘ |

### 7.3 Yorum

- **Yanıt süresi ve throughput:** Ortalama 134 ms, 90. persentil 169 ms, 99. persentil 314 ms. Saniyede yaklaşık 60 istek ile APDEX 0,989 (tolerans eşiği 500 ms). Yük altında yanıt süresinde belirgin bir bozulma yok. Transfer, iki hesabı ve iki işlem kaydını güncellediği için yatırma ve sorgulamadan biraz yavaş (ortalama 140-145 ms ve 128-135 ms). En yüksek değer (910 ms) tek bir örnektir (test başındaki ilk hesap oluşturma isteği).
- **Darboğaz:** Bu yük düzeyinde (50 kullanıcı) bir performans darboğazı görülmedi.
- **Eşzamanlılık bir hataya yol açtı:** Yanıt süreleri iyi olmasına rağmen veri doğru değil. 2.166 para yatırma isteğinin tamamı HTTP 200 döndü (hata %0), ama A hesabının bakiyesi 369 TL eksik çıktı (**H-13**). Transferlerde 1.222 isteğin 45'i HTTP 500 verdi ve C + D toplamı 8 TL eksildi (**H-14**). Başarılı HTTP kodu tek başına doğruluk göstermiyor. Bu iki hata birim ve entegrasyon testlerinde görünmedi, çünkü o testler istekleri tek tek ve sırayla gönderiyor.
- **Hata yüzdesi (%0,85):** Rakam transfer hatalarını ve iki tutarlılık kontrolünün başarısızlığını içerir. Para yatırma ve bakiye sorgulama isteklerinin kendisi hatasızdır.
- **Sınırlılık:** Test canlı ve paylaşımlı bir servise karşı tek koşu olarak yapıldı. Kaybolan tutarlar ve hata yüzdeleri koşudan koşuya değişebilir, hatanın varlığı ise tekrarlanabilir bir sonuçtur.

## 8. CI/CD Pipeline

GitHub Actions iş akışı `.github/workflows/ci.yml` dosyasındadır, her `push` ile çalışır ve tek iş (`test-and-report`) içerir. İş, Java 17 (Temurin) kurar, Maven bağımlılıklarını önbelleğe alır ve şu adımları çalıştırır:

| Adım | Açıklama |
|---|---|
| Testleri çalıştır | `@hata` etiketli olmayan testler (`-DexcludedGroups=hata`). Bu adımın yeşil olması zorunlu. |
| Test sonuçlarını ayır | Sonraki adımlar için test sonuçlarını ayırır. |
| Bulunan hata testlerini çalıştır (`@hata`) | Yalnızca `@hata` etiketli 52 testi çalıştırır. Bu testler kasıtlı hataları yakaladığı için kırmızı olmaları beklenir, adım bu yüzden iş akışını başarısız saymaz. |
| Bulunan hata testlerinin özeti | Sonucu Summary sayfasına yazar. |
| JaCoCo raporu üret / yükle | Kapsama raporunu artifact olarak yükler. |
| Test sonuçları (Surefire XML) / Checkstyle raporu yükle | Raporları artifact olarak yükler. |

**Örnek çalıştırma:** commit `117c41d` (`main`), **Status: Success**, süre 1 dk 6 sn, 3 artifact. Summary sayfasındaki `@hata` özeti:

- Toplam: **52**
- Hatayı yakalayan (kırmızı): **52**
- Geçen (hata artık yakalanmıyor olabilir): **0**

![GitHub Actions: çalıştırma Success, Summary sayfasında @hata özeti (52 / 52 / 0)](img/ci-ozet.png)

Sayfanın altındaki **Annotations: 1 error** bildirimi beklenen bir durumdur. `@hata` adımında Maven, hata yakalayan testler kırmızı olduğu için `BUILD FAILURE` yazar. Bu, 52 kasıtlı hatanın yakalandığını gösterir. İş akışı genel olarak yeşil kalır.

## 9. Bulunan Hatalar

Kara kutu testleriyle **18 test** başarısız oldu (hepsi `@Tag("hata")` ile etiketli). Bu 18 test **11 ayrı hataya** dayanıyor: H-01, H-04, H-06 ve H-08 ikişer testle, H-10 üç testle, H-11 iki testle yakalandı. H-02, H-03, H-05, H-07 ve H-09 birer testle yakalandı.

BDD ve entegrasyon testleriyle bu hataların çoğu ikinci kez, farklı bir teknikle yakalandı (bkz. 9.1). BDD ve entegrasyon testleri yalnızca bir yeni hata ortaya çıkardı: **H-12** (olmayan hesap sorgusu HTTP katmanında 404 yerine 200 dönüyor). Yük testi (JMeter, Bölüm 7) iki eşzamanlılık hatası daha ortaya çıkardı: **H-13** ve **H-14**. Böylece toplam **14 ayrı hata** bulundu (4 Kritik, 5 Yüksek, 4 Orta, 1 Düşük). Etiketli (kırmızı) test sayısı: kara kutu 18, beyaz kutu 11, BDD 14, entegrasyon 9, toplam **52**; etiketsiz (yeşil) test sayısı **196**. H-13 ve H-14 birim ya da entegrasyon testlerinde değil, yük testinde (JMeter tutarlılık kontrolleri) kanıtlandığı için bunlara ait `@hata` etiketli test yoktur.

**Yalnızca canlı servis ya da eşzamanlılık altında bulunabilen bulgular:** H-13 ve H-14, yalnızca çok sayıda isteğin aynı anda gönderildiği yük testinde görünür. H-02, H-03 ve H-12 canlı serviste de doğrulandı (Bölüm 6.5), ancak bunlar zaten yerelde bulunmuştu.

| Hata No | Açıklama | Kural | Yakalayan Test | Teknik | Etki |
|---|---|---|---|---|---|
| H-01 | 0 TL para yatırma reddedilmiyor | R-2.2 | `deposit_sifirMiktar_reddedilmeli` (EP-02), `deposit_sifirTL_sinirDegeri` (BVA-01) | EP, BVA | Orta |
| H-02 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | R-1.4 | `createAccount_negatifBaslangicBakiyesi_reddedilmeli` (EP-09) | EP | Yüksek |
| H-03 | Bakiyenin tamamı çekilemiyor (çekim tutarı = bakiye iken yetersiz bakiye hatası) | R-3.4 | `withdraw_tamBakiye_cekilebilmeli` (BVA-08) | BVA | Orta |
| H-04 | Bakiyesi olan hesap (ACTIVE veya FROZEN) kapatılabiliyor | R-7.2 | `hesap_aktifHesapBakiyeliKapatilamaz` (ST-04), `hesap_dondurulmusBakiyeliHesapKapatilamaz` (ST-08) | Durum geçişi | Kritik |
| H-05 | Aynı hesaba transfer yapılabiliyor | R-4.4 | `transfer_ayniHesap_reddedilmeli` (KT-04) | Karar tablosu | Yüksek |
| H-06 | Hedef hesabın durumu kontrol edilmiyor: FROZEN ve CLOSED hedefe transfer yapılabiliyor | R-4.3 | `transfer_hedefDondurulmus_reddedilmeli` (KT-03), `transfer_hedefKapali_reddedilmeli` (KT-19) | Karar tablosu | Yüksek |
| H-07 | Dondurulmuş hesap tekrar dondurulabiliyor | R-5.1 | `hesap_dondurulmusHesapTekrarDondurulamaz` (ST-06) | Durum geçişi | Yüksek |
| H-08 | Durumu ACTIVE olmayan (FROZEN / CLOSED) hesaptan para çekilebiliyor | R-3.3 | `withdraw_dondurulmusHesap_reddedilmeli` (EP-12), `withdraw_kapaliHesap_durumHatasiVermeli` (EP-13b) | EP | Yüksek |
| H-09 | PREMIUM hesapta günlük limitin tam değeri (20.000 TL) çekilemiyor | R-3.5 (Bölüm 3) | `withdraw_premiumGunlukLimit_tam20000` (KT-08) | Karar tablosu (limit) | Orta |
| H-10 | Aylık faiz yanlış hesaplanıyor (1.000 TL ve 2.500,50 TL örneklerinde beklenen bakiye çıkmıyor) | R-8.2, R-8.3 | `interest_standart1000_2_50Faiz` (EP-31), `interest_premium1000_4_17Faiz` (EP-32), `interest_premium2500_50_10_42Faiz` (EP-34) | EP | Kritik |
| H-11 | Reddedilen para yatırma / çekme denemeleri için FAILED işlem kaydı oluşmuyor | R-2.7, R-3.8 | `deposit_reddedilen_failedKaydiOlusur` (EP-27), `withdraw_reddedilen_failedKaydiOlusur` (EP-28) | EP | Düşük |
| H-12 | Olmayan hesap sorgulanınca 404 yerine 200 OK ve boş gövde dönüyor | R-10.2 | `getAccount_bulunamayan_404Donmeli` (API-09) | Entegrasyon (API) | Orta |
| H-13 | Eşzamanlı para yatırmada güncellemeler kayboluyor (lost update): HTTP 200 dönen yatırmalar bakiyeye yansımıyor | R-2.5 | JMeter `Kontrol: A bakiyesi` (JSR223 tutarlılık kontrolü) | Performans / eşzamanlılık (JMeter) | Kritik |
| H-14 | Eşzamanlı transferde bazı istekler HTTP 500 veriyor ve iki hesabın toplam bakiyesi korunmuyor | G-5, R-4.6 | JMeter tutarlılık kontrolü (C + D toplamı) ve transfer örnekleyicileri | Performans / eşzamanlılık (JMeter) | Kritik |

### 9.1 Hata × teknik eşleşmesi

Her hata hangi teknikle, hangi testle yakalandı:

| Hata | Kara kutu | BDD | Entegrasyon | Canlı servis (Postman) | Yük testi (JMeter) |
|---|---|---|---|---|---|
| H-01 | EP-02, BVA-01 | | API-11 | | |
| H-02 | EP-09 | `hesap_acma` (negatif bakiye, 2 satır) | API-05 | 201 Created döndü | |
| H-03 | BVA-08 | `para_cekme` (bakiyenin tamamı) | API-18 | 422 döndü | |
| H-04 | ST-04, ST-08 | `hesap_durumu` (bakiyeli ACTIVE ve FROZEN hesapta KAPAT, 2 satır) | API-31 | | |
| H-05 | KT-04 | `transfer` (aynı hesaba transfer) | API-44 | | |
| H-06 | KT-03, KT-19 | `transfer` (dondurulmuş hesaba transfer) | API-47 | | |
| H-07 | ST-06 | `hesap_durumu` (FROZEN hesapta DONDUR) | API-24 | | |
| H-08 | EP-12, EP-13b | `para_cekme` (dondurulmuş hesaptan çekim) | API-22 | | |
| H-09 | KT-08 | `para_cekme` (PREMIUM 20000 satırı) | | | |
| H-10 | EP-31, EP-32, EP-34 | `faiz` (3 satır) | | | |
| H-11 | EP-27, EP-28 | `para_cekme` (reddedilen çekim FAILED) | | | |
| H-12 | | | API-09 | 200 döndü | |
| H-13 | | | | | `Kontrol: A bakiyesi` |
| H-14 | | | | | C + D toplam kontrolü (`Kontrol: D bakiyesi` satırı başarısız), transfer 500 hataları |

Yorum: 14 hatanın 11'i servis katmanında kara kutu testleriyle bulundu. BDD aynı hataları iş diliyle ve çalıştırılabilir belge olarak yeniden doğruladı. H-12 yalnızca HTTP katmanında (denetleyici) görünür, servis testleriyle bulunamaz. Bu da entegrasyon testlerinin tek başına değer kattığı noktadır. H-13 ve H-14 ise yalnızca eşzamanlı yük altında ortaya çıkar. Tek tek ve sırayla çalışan hiçbir test bunları göstermez, bu yüzden yük testi diğer tekniklerin yerini tutmaz, onları tamamlar.

### Hata detayları

**H-01: 0 TL yatırma**
- Yeniden üretme: STANDARD hesap aç (bakiye 100), `deposit(hesapNo, 0.0)` çağır.
- Beklenen: İşlem reddedilir (400), bakiye 100 kalır.
- Gerçekleşen: İşlem hatasız tamamlandı. Log'da "Para yatırıldı: ... tutar=0.0" görüldü.

**H-02: Negatif başlangıç bakiyesi**
- Yeniden üretme: `createAccount("Ali", "STANDARD", -1.0)` çağır.
- Beklenen: Reddedilir (400).
- Gerçekleşen: Hesap oluşturuldu.

**H-03: Tam bakiye çekimi**
- Yeniden üretme: STANDARD hesap aç (bakiye 1000), `withdraw(hesapNo, 1000.0)` çağır.
- Beklenen: Çekim başarılı, bakiye 0.
- Gerçekleşen: `InsufficientBalanceException: Yetersiz bakiye`.
- Olası neden (kaynak kod incelemesinde görüldü): `AccountService.ensureSufficientBalance` içinde `amount >= balance` kullanılmış, `amount > balance` olmalı (satır 201). Aynı bakiye kuralı transferde doğru çalışıyor (KT-06 geçiyor).

**H-04: Bakiyeli hesabı kapatma**
- Yeniden üretme: STANDARD hesap aç (bakiye 100), `closeAccount(hesapNo)` çağır. Aynısını önce `freezeAccount` yaparak da dene.
- Beklenen: InvalidAccountStateException (409), durum ACTIVE/FROZEN kalır.
- Gerçekleşen: Hesap kapatıldı, müşterinin parası hesapta kaldı.

**H-05: Aynı hesaba transfer**
- Yeniden üretme: STANDARD hesap aç (bakiye 1000), `transfer(a, a, 100.0)` çağır.
- Beklenen: Reddedilir (400), bakiye değişmez.
- Gerçekleşen: Log'da "Transfer tamamlandı: X -> X" görüldü.

**H-06: Hedef hesap durumu kontrol edilmiyor**
- Yeniden üretme: İki hesap aç, hedefi dondur (KT-03) ya da kapat (KT-19), kaynaktan hedefe 100 TL transfer et.
- Beklenen: InvalidAccountStateException (409), bakiyeler değişmez.
- Gerçekleşen: Transfer tamamlandı. Kaynak tarafındaki kontrol (KT-02, KT-07) çalışıyor, yalnızca hedef kontrolü eksik.

**H-07: Çift dondurma**
- Yeniden üretme: Hesap aç, `freezeAccount` iki kez çağır.
- Beklenen: İkinci çağrı InvalidAccountStateException (409).
- Gerçekleşen: İkinci çağrı da başarılı.

**H-08: Durumu ACTIVE olmayan hesaptan çekim**
- Yeniden üretme: (a) STANDARD hesap aç (bakiye 100), `freezeAccount`, ardından `withdraw(hesapNo, 50.0)`. (b) Bakiye 100 olan hesabı `closeAccount` ile kapat (H-04 sayesinde kapanabiliyor), ardından `withdraw(hesapNo, 50.0)`.
- Beklenen: InvalidAccountStateException (409), bakiye 100 kalır.
- Gerçekleşen: (a) Çekim kabul edildi. (b) InvalidAccountStateException fırlatılmadı.
- Not: EP-13 (CLOSED, bakiye 0) yetersiz bakiye hatasıyla yanlış sebepten geçiyordu. Bu yüzden durum kontrolünü ayrıca sınayan EP-13b eklendi.

**H-09: PREMIUM günlük çekim limitinin tam değeri**
- Yeniden üretme: PREMIUM hesap aç (bakiye 30.000), `withdraw(hesapNo, 20000.0)` çağır.
- Beklenen: Limit kapsayıcıdır (Bölüm 3), çekim başarılı olmalı, bakiye 10.000.
- Gerçekleşen: `LimitExceededException: Günlük çekim limiti aşıldı: 20000.0 TL`. Çekim reddedildi, bakiye 30.000 kaldı.
- Olası neden (kaynak kod incelemesinde görüldü): `AccountService.checkDailyWithdrawalLimit` içinde PREMIUM dalında `total >= PREMIUM_DAILY_WITHDRAWAL_LIMIT` kullanılmış (satır 216), `>` olmalı. STANDARD dalı doğru (`>`).
- Aynı hata BDD'de (`para_cekme.feature`, PREMIUM 20000 satırı) da yakalandı.
- Not: PREMIUM 6.000 TL çekim geçiyor (KT-10), 20.000,01 TL doğru reddediliyor (KT-09), ama tam 20.000,00 TL çekilemiyor. Sınır değerde yanlış karşılaştırma ya da limit değerinin 20.000'in altında olması olasılığı var.

**H-10: Faiz hesabı**
- Yeniden üretme: STANDARD hesap aç (bakiye 1000), `calculateInterest(hesapNo)` çağır. PREMIUM 1000 ve PREMIUM 2500,50 için de tekrarla.
- Beklenen: 1.002,50 / 1.004,17 / 2.510,92 (Gereksinimler §5.8 örnekleri).
- Gerçekleşen: STANDARD 1.000 TL için 1.002,00 (beklenen 1.002,50); PREMIUM 1.000 TL için 1.004,00 (beklenen 1.004,17); PREMIUM 2.500,50 TL için 2.510,50 (beklenen 2.510,92). Faizin kuruş kısmı kayboluyor.
- Olası neden (kaynak kod incelemesinde görüldü): `AccountService.calculateInterest` içinde `account.getBalance().longValue() * annualRate / 100 / 12` kullanılmış (satır 171). Bakiye `long`'a çevrilerek kuruşlar atılıyor, bölmeler tam sayı bölmesi olarak yapılıyor ve kuruşa yuvarlama yok. 12.000 TL gibi bölme sonucu tam çıkan bakiyelerde sonuç doğru göründüğü için EP-33 geçiyor.
- Aynı hata BDD'de (`faiz.feature`, `@hata` Examples bloğunun 3 satırı) da yakalandı.
- Beyaz kutu testleri de aynı hatayı kuruşlu bakiyelerle gösterdi: WB-41 (STANDARD, bakiye 1.000,99): beklenen 1.003,49, gerçekleşen 1.002,99. WB-42 (PREMIUM, bakiye 1.000,99): beklenen 1.005,16, gerçekleşen 1.004,99. Faiz yalnızca tam kısmın üzerinden hesaplanıyor, kuruşlar faize katılmıyor.
- Not: STANDARD 12.000 TL için sonuç doğru (30,00, EP-33). Hata bakiyeye ya da yuvarlamaya bağlı görünüyor.

**H-11: FAILED işlem kaydı**
- Yeniden üretme: (a) Hesap aç (bakiye 100), dondur, `deposit(hesapNo, 50.0)` dene, `getTransactionHistory` ile geçmişe bak. (b) Hesap aç (bakiye 100), `withdraw(hesapNo, 500.0)` dene (yetersiz bakiye), geçmişe bak.
- Beklenen: Her iki durumda 1 adet FAILED kaydı (DEPOSIT / WITHDRAWAL), balanceAfter 100 (R-2.7, R-3.8, Bölüm 6).
- Gerçekleşen: Her iki durumda da işlem geçmişi boş (0 kayıt) döndü, FAILED kaydı oluşmadı.
- Aynı hata BDD'de (`para_cekme.feature`, "Reddedilen çekim FAILED olarak kaydedilmeli" senaryosu) da yakalandı.

**H-12: Olmayan hesap sorgusu 200 dönüyor**
- Yeniden üretme: Uygulama çalışırken `GET /api/accounts/0000000000` isteği at (olmayan hesap numarası).
- Beklenen: `404 Not Found` (R-10.2, `API.md`).
- Gerçekleşen: `200 OK` ve boş (`null`) gövde.
- Olası neden (kaynak kod incelemesinde görüldü): `AccountController.getAccount` içinde `.orElse(ResponseEntity.ok(null))` kullanılmış. Hesap bulunamayınca `AccountNotFoundException` fırlatılmıyor.
- Not: Hesap getiren diğer işlemler (yatırma, çekme, dondurma, geçmiş) olmayan hesapta doğru şekilde 404 dönüyor. Yalnızca bu uç nokta hatalı.
- Yakalayan test: `getAccount_bulunamayan_404Donmeli` (API-09, MockMvc).
- Canlı serviste de doğrulandı (Bölüm 6.5): `GET /api/accounts/0000000000` 200 ve boş gövde döndü.

**H-13: Eşzamanlı para yatırmada kayıp güncelleme**
- Yeniden üretme: `performans/bankaccount-yuk-testi.jmx` Senaryo 1. A hesabını 1.000 TL ile aç, 50 eşzamanlı kullanıcı 60 sn boyunca A hesabına 1 TL yatırsın ve bakiye sorgulasın. Test sonunda A bakiyesini oku.
- Beklenen: Bakiye = 1.000 + başarılı yatırma sayısı = 1.000 + 2.166 = **3.166** (R-2.5: yatırılan tutar bakiyeye eklenir).
- Gerçekleşen: Bakiye **2.797**, yani **369 TL kayıp**. 2.166 yatırma isteğinin hepsi HTTP 200 döndü (hata %0). Kullanıcıya başarılı denmiş, para hesaba işlenmemiş.
- Olası neden (kaynak kod incelemesinde görüldü): `AccountService.deposit` bakiyeyi "oku, topla, yaz" sırasıyla güncelliyor (satır 86-87). Serviste kilit ya da sürüm kontrolü görünmüyor, iki istek aynı bakiyeyi okursa biri ötekinin yazdığını eziyor. Nedeni ayrıca doğrulayan bir test yazılmadı.
- Neden diğer testlerde görünmedi: Birim ve entegrasyon testleri istekleri tek tek ve sırayla gönderir. Kayıp güncelleme yalnızca eşzamanlı isteklerde oluşur.
- Yakalayan test: JMeter `tearDown` bölümündeki `Kontrol: A bakiyesi` (JSR223 Groovy) örnekleyicisi.

**H-14: Eşzamanlı transferde HTTP 500 ve tutarlılık kaybı**
- Yeniden üretme: `performans/bankaccount-yuk-testi.jmx` Senaryo 2. C ve D hesaplarını 100.000 TL ile aç, 20 eşzamanlı kullanıcı 30 sn boyunca C→D ve D→C yönünde 1 TL transfer etsin. Test sonunda C ve D bakiyelerini topla.
- Beklenen: Transfer iki hesabın toplamını değiştirmez, toplam **200.000** kalır (G-5: transfer ya tamamen yapılır ya hiç yapılmaz). Geçerli transferler 200 döner (R-4.6).
- Gerçekleşen: 1.222 transfer isteğinin **45'i HTTP 500** verdi (C→D 16 / 616 = %2,60, D→C 29 / 606 = %4,79). C + D toplamı **199.992**, yani **8 TL kayıp**.
- Olası neden (kaynak kod incelemesinde görüldü): `AccountService.transfer` kaynak ve hedef hesabı birbirinden ayrı `save` çağrılarıyla güncelliyor (satır 122-127) ve eşzamanlılık denetimi yok. HTTP 500 alan isteklerin yarım kalıp kalmadığı ayrıca doğrulanmadı.
- Yakalayan test: JMeter `tearDown` bölümündeki C + D toplam kontrolü (dashboard'da `Kontrol: D bakiyesi` satırı %100 hatalı) ve transfer örnekleyicilerinin HTTP 500 yanıtları.

## 10. Sonuç ve Değerlendirme

BankAccount API'sine statik analiz, kara kutu (denklik sınıfı, sınır değer, karar tablosu, durum geçişi), beyaz kutu, TDD, BDD, entegrasyon (MockMvc ve Postman), canlı servis keşif testi, JMeter yük testi ve CI/CD uygulandı. Toplam **14 ayrı hata** bulundu: 4 Kritik (H-04, H-10, H-13, H-14), 5 Yüksek (H-02, H-05, H-06, H-07, H-08), 4 Orta (H-01, H-03, H-09, H-12), 1 Düşük (H-11). `src/main` altındaki kod değiştirilmedi, tüm hatalar testlerle kanıtlandı.

### 10.1 Tekniklerin katkısı

| Teknik | Sonuç | Katkısı |
|---|---|---|
| Statik analiz | Checkstyle 0 ihlal. SonarQube for IDE 6 bulgu (bakım ve okunabilirlik) | İş kuralı hatası bulmadı. Tek ilişki: kullanılmayan `target` parametresi ile H-06. |
| Kara kutu | 93 test, 18 kırmızı | 11 ayrı hata (H-01 … H-11). En verimli teknik. |
| Beyaz kutu | Dal kapsamı %96,4, 11 kırmızı test | Aynı hataları kaynak koddaki dallar üzerinden yeniden yakaladı. |
| TDD | Hesap özeti uç noktası, 3 commit (kırmızı, yeşil, yeniden düzenleme) | Yeni özellik testle başladı. Eklenen kod, kapsamada 2 dalı açıkta bıraktı (Bölüm 3.2). |
| BDD | 50 test, 14 kırmızı | Aynı hataları iş diliyle belgeledi. |
| Entegrasyon (MockMvc) | 51 test, 9 kırmızı | 1 yeni hata: H-12 (yalnızca HTTP katmanında görünür). |
| Postman ve canlı servis | 28 / 28 normal akış testi geçti, 3 keşif testi | H-02, H-03, H-12 canlı serviste de doğrulandı. |
| JMeter yük testi | 5.532 istek, ortalama 134 ms, 90p 169 ms | 2 yeni hata: H-13, H-14 (yalnızca eşzamanlılık altında). |
| CI/CD | `@hata` özeti: 52 / 52 yakalandı | Hata yakalayan testler ayrı adımda çalışıyor, iş akışı yeşil. |

### 10.2 Değerlendirme

- **Statik analiz tek başına yetersiz.** 14 hatanın hiçbirini (sınır, durum, faiz, eşzamanlılık) araç işaretlemedi. Bu hatalar, beklenen sonucu gereksinimden çıkarıp doğrulayan testlerle bulundu.
- **Sınır değer ve durum testleri en verimli oldu.** H-03 (`>=` yerine `>`) ve H-09 (limit karşılaştırması) sınırda test edilince ortaya çıktı. Ara değerlerle yapılan testler bu hataları göstermiyordu (örneğin PREMIUM 6.000 TL çekimi geçiyor, tam 20.000 TL çekimi geçmiyor).
- **Test, yanlış nedenle geçebilir.** EP-13 (kapalı hesaptan çekim) bakiye 0 olduğu için yetersiz bakiye hatasıyla "geçiyordu". Durum kontrolünü gerçekten sınamak için EP-13b eklendi ve H-08 böyle bulundu.
- **Servis testleri HTTP katmanındaki hatayı göremez.** H-12, yalnızca denetleyici katmanındaki `ok(null)` yüzünden ortaya çıktı.
- **Başarılı HTTP kodu doğruluk garantisi değildir.** Yük testinde para yatırma isteklerinin %100'ü HTTP 200 döndü, ama bakiyede 369 TL eksik çıktı. Eşzamanlılık hataları ancak yük altında bakiye tutarlılığı kontrol edilerek bulunabildi.
- **Kapsama doğruluk göstermez.** Dal kapsamı %96 ile %100 arasındayken 14 hatanın hepsi kodda duruyordu. Kapsama, kodun çalıştırıldığını gösterir, doğru sonuç verdiğini değil. Hataları kapsama değil, beklenen sonucu denetleyen doğrulamalar (assert) buldu.

### 10.3 Sınırlılıklar

- Statik analiz IDE eklentisiyle yapıldı, bir SonarQube sunucusuna bağlanılmadı.
- Yük testi canlı ve paylaşımlı bir servise karşı tek koşu olarak yapıldı. Kaybolan tutarlar (369 TL, 8 TL) ve hata yüzdeleri koşuya göre değişebilir. H-13 ve H-14'ün nedenleri kaynak koddan çıkarıldı, ayrıca bir testle doğrulanmadı.
- Postman koleksiyonu normal akışı ve 3 keşif isteğini kapsıyor. Canlı servisin kaynak kodu görülemediği için canlıdaki nedenler yerel kaynak koddan yorumlandı.

### 10.4 Düzeltme önerileri

Aşağıdakiler yalnızca öneridir, ödev gereği kodda değişiklik yapılmadı:

- `ensureSufficientBalance` içinde `>=` yerine `>`, PREMIUM günlük limitte `>=` yerine `>` (H-03, H-09).
- Transferde hedef hesabın durumunu da kontrol etmek, aynı hesaba transferi reddetmek (H-05, H-06).
- Faizi `BigDecimal` ile hesaplayıp kuruşa yuvarlamak (H-10).
- Para çekme ve yatırmada durum kontrolü, kapatmada bakiye kontrolü, dondurmada mevcut durum kontrolü (H-04, H-07, H-08).
- Olmayan hesapta `AccountNotFoundException` fırlatıp 404 döndürmek, reddedilen işlemler için `FAILED` kaydı oluşturmak (H-12, H-11).
- Bakiye güncellemelerinde kilit (pessimistic lock) ya da sürüm alanı (optimistic lock) kullanıp transferi tek işlemde, tutarlı biçimde yapmak (H-13, H-14).

### 10.5 Hangi hata yalnızca hangi teknikle bulundu?

| Hata | Yalnızca bu teknikle bulundu | Neden diğer teknikler göremedi |
|---|---|---|
| H-12 | Entegrasyon testi (MockMvc, canlıda Postman) | Servis katmanı `Optional` döndürür. `ok(null)` yalnızca denetleyicide, HTTP katmanında görülür. |
| H-13, H-14 | Eşzamanlı yük testi (JMeter) | Birim, kara kutu, BDD ve entegrasyon testleri istekleri tek tek ve sırayla gönderir. Kayıp güncelleme ve HTTP 500 yalnızca aynı anda gelen isteklerde oluşur. |
| H-08 (kapalı hesap) | Kara kutu, durum kontrolünü ayrıca sınayan EP-13b | EP-13 aynı sonucu yetersiz bakiye nedeniyle verdiği için yanlış nedenle geçiyordu. |
| H-10 (faiz) | Kuruşlu bakiyeyle yapılan testler (EP-31, EP-32, EP-34, WB-41, WB-42) | 12.000 TL gibi bölme sonucu tam çıkan örnek (EP-33) doğru geçtiği için hata görünmüyordu. |

Diğer 10 hata (H-01 … H-07, H-09, H-11 ve H-08'in EP-12 kısmı) birden fazla teknikle yakalandı (bkz. 9.1).

### 10.6 Projeye yeniden başlasaydım neyi farklı yapardım?

1. **Eşzamanlılık ve yük testini en başta planlardım.** En ciddi iki hata (H-13, H-14) en son, yük testi aşamasında bulundu. Canlı servise karşı kısa bir eşzamanlı test ilk günlerde yapılsaydı bu hatalara daha çok zaman ayırabilirdim.
2. **Her testin doğru nedenle kırmızı ya da yeşil olduğunu baştan kontrol ederdim.** EP-13 yanlış nedenle geçti ve H-08'in bir kısmını gizledi. Beklenen hata türünü (istisna sınıfı ve kural kodu) her teste en başta açıkça yazardım.
3. **Ondalık ve kuruşlu değerlerle de test ederdim.** Yalnızca "yuvarlak" tutarlarla (12.000 TL) yazılan testler faiz hatasını (H-10) göstermedi.
4. **Statik analizi sunucuya bağlı SonarQube ile yapardım.** IDE eklentisi yalnızca 6 bakım bulgusu verdi. Sunucu tarafı kurallar ve güvenlik taraması daha fazlasını gösterebilirdi.
5. **TDD ile eklediğim özelliği tam kapsardım.** `getSummary` içindeki iki açık dalı (TRANSFER ve INTEREST kayıtlı hesap özeti, FAILED kayıt) test edip dal kapsamını %100'de tutardım.
6. **H-13 ve H-14'ün nedenini ayrı bir testle doğrulardım.** Nedenleri kaynak kod incelemesinden çıkarıldı, bir testle kanıtlanmadı (bkz. 10.3).

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

Ayrı repo: https://github.com/tubaa36/bil002-selenium-24010903068 (Selenium WebDriver 4, Cucumber-JVM 7, JUnit Platform Suite, Java 17, Maven).

## K2.1 Seçilen Uygulama

- **Site / uygulama:** Sauce Demo, https://www.saucedemo.com
- **Neden seçildi:** Otomasyon alıştırması için hazırlanmış, herkese açık bir demo e-ticaret sitesidir. Kayıt gerektirmez (herkese açık test kullanıcısı `standard_user` ile girilir) ve giriş, sepet ve ödeme akışlarını tek yerde sunar.
- **Test edilen akışlar (3):** (1) Giriş (geçerli ve geçersiz bilgiler), (2) Sepet (ürün ekleme, sepeti görüntüleme, boş sepet), (3) Ödeme (bilgileri girip siparişi tamamlama, eksik bilgiyle uyarı).

## K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|---|---|---|---|---|
| `giris.feature` | 2 tanım (4 test) | 1 pozitif, 1 negatif | Evet (negatif senaryo) | Geçerli kullanıcıyla giriş yapınca ürünler sayfası görünür. Geçersiz bilgilerle (örneğin yanlış şifre, boş kullanıcı adı) uygun hata mesajı gösterilir. |
| `sepet.feature` | 4 tanım (5 test) | Pozitif ve sınır durum (boş sepet) | Evet (birden fazla ürün) | Ürün sepete eklenince sepet simgesindeki sayı artar. Eklenen ürün sepet sayfasında listelenir. Birden fazla ürün eklenir. Ürün eklenmezse sepet boştur. |
| `odeme.feature` | 2 tanım (4 test) | 1 pozitif, 1 negatif | Evet (negatif senaryo) | Bilgiler girilip sipariş tamamlanınca onay görünür. Eksik bilgiyle devam edilince ödeme formunda uyarı gösterilir. |
| **Toplam** | **8 tanım, 13 çalışan test** | | 3 Outline | |

Feature dosyaları `src/test/resources/features/` altındadır. Gherkin anahtar sözcükleri İngilizce (`Given`, `When`, `Then`), adım metinleri Türkçedir.

## K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|---|---|
| `BasePage` | Tüm sayfaların ortak tabanı: sürücüyü tutar, bekleme (`WebDriverWait`) ve tıklama / yazma / okuma yardımcılarını sağlar. |
| `LoginPage` | Giriş sayfası: kullanıcı adı, şifre, giriş düğmesi, hata mesajı. |
| `InventoryPage` | Ürünler sayfası: ürün listesi, "sepete ekle" düğmeleri, sepet simgesi ve ürün sayacı. |
| `CartPage` | Sepet sayfası: sepetteki ürünler ve ödeme adımına geçiş. |
| `CheckoutPage` | Ödeme adımları: ad, soyad ve posta kodu formu, devam / bitir düğmeleri, uyarı mesajı ve sipariş onay ekranı. |

Diğer sınıflar (`src/test/java/tr/edu/sakarya/bil002/selenium/`): `stepdefs/GirisAdimlari`, `SepetAdimlari`, `OdemeAdimlari` (adım tanımları, her feature için ayrı sınıf), `stepdefs/Hooks` (senaryo öncesi ve sonrası), `stepdefs/DriverYoneticisi` (tarayıcı kurulumu), `runner/CucumberTestRunner` (JUnit Platform Suite, `features` klasörünü çalıştırır). Locator ve tıklama ayrıntıları yalnızca Page sınıflarında tutulur, adım tanımları sayfa nesnelerinin metotlarını çağırır.

## K2.4 Bekleme (Wait) Stratejisi

Bekleme mantığı `BasePage` içindedir: 10 saniyelik `WebDriverWait` ve `ExpectedConditions` kullanılır. Bir eleman üzerinde işlem yapılmadan önce sayfa nesnesi onu bekler, adım tanımlarında bekleme kodu yoktur. `Thread.sleep` hiçbir yerde kullanılmamıştır. Böylece sayfa yavaş yüklense de test sabit bir süre beklemeden, eleman hazır olur olmaz devam eder.

## K2.5 Karşılaşılan Sorunlar ve Çözümler

| Sorun | Çözüm |
|---|---|
| Türkçe Gherkin anahtar sözcükleri (ör. `Eğer`) geçerli değildi | Anahtar sözcükler İngilizce (`Given/When/Then`), adım metinleri Türkçe tutuldu. |
| Surefire, `CucumberTestRunner` sınıfını varsayılan ad desenlerinde bulamadığı için testler çalışmadı | `pom.xml`'de `<includes>**/CucumberTestRunner.java</includes>` eklendi. |
| Chrome'un şifre yöneticisi açılır penceresi giriş sonrası sayfayı engelleyebiliyordu | Tarayıcı başlatılırken Chrome tercihleriyle bu pencere kapatıldı. |
| `SepetAdimlari.java` yanlış klasörde olduğu için adımlar "tanımsız" göründü ve yalnızca giriş senaryoları çalıştı | Dosya doğru paket klasörüne (`stepdefs`) taşındı, 13 senaryonun hepsi çalıştı. |
| Cucumber adım tanımları tüm sınıflar arasında ortak olduğu için aynı cümle iki sınıfta tanımlanamıyor | Cümle kalıpları sınıflar arasında çakışmayacak şekilde ayrı yazıldı. |
| Durum paylaşımı: sayfa nesneleri durum tutmuyor | Sayfa nesneleri durumsuz sarmalayıcı olarak her adım sınıfında oluşturulur, durum adım sınıfının kendisinde tutulur. |
| `target/` ve `.idea/` klasörleri yanlışlıkla commit edildi | `.gitignore`'a eklendi, `git rm -r --cached` ile takipten çıkarıldı, commit düzeltildi. |
| Konsolda "Unable to find CDP implementation" uyarısı | Selenium'un Chrome sürümüyle ilgili bilgi uyarısıdır, testleri etkilemiyor, yok sayıldı. |

## K2.6 Çalıştırma Sonucu

`mvn test` komutu: **Tests run: 13, Failures: 0, Errors: 0, Skipped: 0**, `BUILD SUCCESS` (yaklaşık 28 sn). Aynı testler başsız (headless) modda `mvn test -Dheadless=true` ile de çalışır.

![mvn test çıktısı: 13 test, 0 hata, BUILD SUCCESS](img/k2-mvn-test.png)

Cucumber HTML raporu `docs/cucumber.html` olarak Kısım 2 reposuna eklenmiştir.

**CI:** Kısım 2 reposunda `.github/workflows/ci.yml` (ubuntu-latest, Java 17 Temurin) `mvn -B test -Dheadless=true` komutunu çalıştırır, `cucumber.html` raporunu ve ekran görüntülerini artifact olarak yükler. Son çalıştırma yeşildir.

**Başarısız senaryoda ekran görüntüsü (ekstra):** `Hooks` sınıfı, bir senaryo başarısız olduğunda tarayıcının ekran görüntüsünü alıp `docs/img/` altına kaydeder. Bunu denemek için bir senaryo bilerek bozuldu: `Tests run: 13, Failures: 1`, `BUILD FAILURE`. Ardından düzeltilip 13/13 yeşile dönüldü.

![Bilerek bozulan senaryoda mvn test çıktısı: 1 başarısız](img/k2-basarisiz-mvn-test.png)

![Başarısız senaryoda alınan ekran görüntüsü](img/k2-basarisiz-senaryo.png)
