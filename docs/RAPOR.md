# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Pamuk Tuba Çelik

**Öğrenci No:** 24010903068

**Tarih:** Aralık 2026

**Kısım 1 Repo URL (BankAccount):** https://github.com/tubaa36/bil002-bankaccount-24010903068

**Kısım 2 Repo URL (Selenium + Cucumber):** (henüz yapılmadı)

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

(Henüz yapılmadı)

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|---|---|---|---|---|
| 1 | | | | | |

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
| KT-08 | `withdraw_premiumGunlukLimit_tam20000` | R-3.5 | PREMIUM | Çekim | 20.000,00 (bakiye 30.000) | 20.000/gün | Kabul, bakiye 10.000 | **[DOLDUR: hata mesajı / gerçekleşen bakiye]** | ✘ (H-09) |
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

(Henüz yapılmadı)

Branch Coverage: %
Statement Coverage: %

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|---|---|---|---|

## 4. TDD Uygulaması

(Henüz yapılmadı)

## 5. BDD Senaryoları

(Henüz yapılmadı)

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|---|---|---|---|

## 6. Entegrasyon ve API Testleri

(Henüz yapılmadı)

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---|---|---|---|---|---|
| API-01 | | | | | |

## 7. Performans Testi Sonuçları

(Henüz yapılmadı)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---|---|---|---|---|

## 8. CI/CD Pipeline

(Ekran görüntüsü eklenecek)

## 9. Bulunan Hatalar

Kara kutu testleriyle **18 test** başarısız oldu (hepsi `@Tag("hata")` ile etiketli). Bu 18 test **11 ayrı hataya** dayanıyor: H-01, H-04, H-06 ve H-08 ikişer testle, H-10 üç testle, H-11 iki testle yakalandı. H-02, H-03, H-05, H-07 ve H-09 birer testle yakalandı.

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
- Gerçekleşen: **[DOLDUR: testin verdiği hata mesajı / hesabın son bakiyesi]**
- Not: PREMIUM 6.000 TL çekim geçiyor (KT-10), 20.000,01 TL doğru reddediliyor (KT-09), ama tam 20.000,00 TL çekilemiyor. Sınır değerde yanlış karşılaştırma ya da limit değerinin 20.000'in altında olması olasılığı var.

**H-10: Faiz hesabı**
- Yeniden üretme: STANDARD hesap aç (bakiye 1000), `calculateInterest(hesapNo)` çağır. PREMIUM 1000 ve PREMIUM 2500,50 için de tekrarla.
- Beklenen: 1.002,50 / 1.004,17 / 2.510,92 (Gereksinimler §5.8 örnekleri).
- Gerçekleşen: **[DOLDUR: üç durumda dönen gerçek bakiyeler]**
- Not: STANDARD 12.000 TL için sonuç doğru (30,00, EP-33). Hata bakiyeye ya da yuvarlamaya bağlı görünüyor.

**H-11: FAILED işlem kaydı**
- Yeniden üretme: (a) Hesap aç (bakiye 100), dondur, `deposit(hesapNo, 50.0)` dene, `getTransactionHistory` ile geçmişe bak. (b) Hesap aç (bakiye 100), `withdraw(hesapNo, 500.0)` dene (yetersiz bakiye), geçmişe bak.
- Beklenen: Her iki durumda 1 adet FAILED kaydı (DEPOSIT / WITHDRAWAL), balanceAfter 100 (R-2.7, R-3.8, Bölüm 6).
- Gerçekleşen: **[DOLDUR: geçmişte kaç kayıt çıktı, durumu neydi]**

## 10. Sonuç ve Değerlendirme

(Tüm teknikler tamamlandıktan sonra yazılacak)

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

(Henüz yapılmadı)
