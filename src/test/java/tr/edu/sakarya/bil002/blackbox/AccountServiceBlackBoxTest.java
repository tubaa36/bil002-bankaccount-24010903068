package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Kara kutu testleri: yalnızca Gereksinimler belgesine bakılarak yazıldı.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    // Her testte yeni hesap açmak için yardımcı metot
    private Account yeniHesap(String tur, double bakiye) {
        return accountService.createAccount("Test Kullanici", tur, bakiye);
    }

    private double bakiye(Account hesap) {
        return accountService.getAccount(hesap.getAccountNumber()).getBalance();
    }

    private String durum(Account hesap) {
        return String.valueOf(accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    // ===================== EP TESTLERİ =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        // EP-01 | R-2.5
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.deposit(h.getAccountNumber(), 500.0);
        assertEquals(600.0, bakiye(h), 0.001);
    }
    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // EP-02 | R-2.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.deposit(h.getAccountNumber(), 0.0));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        // EP-03 | R-2.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.deposit(h.getAccountNumber(), -50.0));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        // EP-04 | R-2.3
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(h.getAccountNumber(), 50.0));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        // EP-05 | R-2.3
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(h.getAccountNumber(), 50.0));
    }

    @Test
    void deposit_premiumGecerliMiktar_basarili() {
        // EP-06 | R-2.4 (PREMIUM limiti 50.000)
        Account h = yeniHesap("PREMIUM", 0.0);
        accountService.deposit(h.getAccountNumber(), 30000.0);
        assertEquals(30000.0, bakiye(h), 0.001);
    }

    @Test
    void createAccount_gecersizHesapTuru_reddedilmeli() {
        // EP-07 | R-1.2
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", "GOLD", 100.0));
    }

    @Test
    void createAccount_bosIsim_reddedilmeli() {
        // EP-08 | R-1.1
        assertThrows(Exception.class,
                () -> accountService.createAccount("   ", "STANDARD", 100.0));
    }
    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_reddedilmeli() {
        // EP-09 | R-1.4
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", "STANDARD", -1.0));
    }

    // ===================== BVA TESTLERİ =====================
    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        // BVA-01 | R-2.2 (sınır: 0 reddedilir)
        Account h = yeniHesap("STANDARD", 0.0);
        assertThrows(Exception.class, () -> accountService.deposit(h.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        // BVA-02 | R-2.2 (0,01 kabul edilir)
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.deposit(h.getAccountNumber(), 0.01);
        assertEquals(0.01, bakiye(h), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        // BVA-03 | R-2.4 (tam 10.000 kabul edilir)
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.deposit(h.getAccountNumber(), 10000.0);
        assertEquals(10000.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        // BVA-04 | R-2.4
        Account h = yeniHesap("STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(h.getAccountNumber(), 10001.0));
    }

    @Test
    void deposit_standartLimitUstuBirKurus_10000_01TL() {
        // BVA-05 | R-2.4 (10.000,01 reddedilmeli)
        Account h = yeniHesap("STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(h.getAccountNumber(), 10000.01));
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        // BVA-06 | R-2.4
        Account h = yeniHesap("PREMIUM", 0.0);
        accountService.deposit(h.getAccountNumber(), 50000.0);
        assertEquals(50000.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_premiumLimitUstu_50000_01TL() {
        // BVA-07 | R-2.4
        Account h = yeniHesap("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(h.getAccountNumber(), 50000.01));
    }
    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // BVA-08 | R-3.4 (bakiyenin tamamı çekilebilir)
        Account h = yeniHesap("STANDARD", 1000.0);
        accountService.withdraw(h.getAccountNumber(), 1000.0);
        assertEquals(0.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // BVA-09 | R-3.4 (bakiye + 0,01 reddedilir)
        Account h = yeniHesap("STANDARD", 1000.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 1000.01));
        assertEquals(1000.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_standartGunlukLimit_tam5000() {
        // BVA-10 | R-3.5 (günlük toplam tam 5.000 kabul)
        Account h = yeniHesap("STANDARD", 10000.0);
        accountService.withdraw(h.getAccountNumber(), 5000.0);
        assertEquals(5000.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_standartGunlukLimitAsimi_5000_01() {
        // BVA-11 | R-3.5 (5.000,01 reddedilir)
        Account h = yeniHesap("STANDARD", 10000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 5000.01));
    }

    @Test
    void withdraw_standartGunlukLimit_ikiCekimToplamiAsar() {
        // BVA-12 | R-3.5 (3000 + 2000 geçer, +0,01 reddedilir)
        Account h = yeniHesap("STANDARD", 10000.0);
        accountService.withdraw(h.getAccountNumber(), 3000.0);
        accountService.withdraw(h.getAccountNumber(), 2000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 0.01));
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // ST-01 | R-5.2
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertEquals("FROZEN", durum(h));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void hesap_donduruldutanAktife() {
        // ST-02 | R-6.2
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        accountService.unfreezeAccount(h.getAccountNumber());
        assertEquals("ACTIVE", durum(h));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void hesap_aktiftenKapali() {
        // ST-03 | R-7.3
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertEquals("CLOSED", durum(h));
    }
    @Tag("hata")
    @Test
    void hesap_aktifHesapBakiyeliKapatilamaz() {
        // ST-04 | R-7.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(h.getAccountNumber()));
        assertEquals("ACTIVE", durum(h));
    }

    @Test
    void hesap_aktifHesapDondurmayiKaldirmaReddedilir() {
        // ST-05 | R-6.1
        Account h = yeniHesap("STANDARD", 0.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(h.getAccountNumber()));
    }
    @Tag("hata")
    @Test
    void hesap_dondurulmusHesapTekrarDondurulamaz() {
        // ST-06 | R-5.1
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(h.getAccountNumber()));
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // ST-07 | R-7.1, R-7.3
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.freezeAccount(h.getAccountNumber());
        accountService.closeAccount(h.getAccountNumber());
        assertEquals("CLOSED", durum(h));
    }
    @Tag("hata")
    @Test
    void hesap_dondurulmusBakiyeliHesapKapatilamaz() {
        // ST-08 | R-7.2
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(h.getAccountNumber()));
        assertEquals("FROZEN", durum(h));
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // ST-09 | R-7.4
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(h.getAccountNumber()));
        assertEquals("CLOSED", durum(h));
    }

    @Test
    void hesap_kapaliHesapDondurulamaz() {
        // ST-10 | R-5.1
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(h.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapTekrarKapatilamaz() {
        // ST-11 | R-7.1
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(h.getAccountNumber()));
    }

    // ===================== KARAR TABLOSU — Transfer =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // KT-01 | R-4.6
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 300.0);
        assertEquals(700.0, bakiye(a), 0.001);
        assertEquals(300.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // KT-02 | R-4.3
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.0));
        assertEquals(1000.0, bakiye(a), 0.001);
        assertEquals(0.0, bakiye(b), 0.001);
    }
    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // KT-03 | R-4.3
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.freezeAccount(b.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.0));
        assertEquals(1000.0, bakiye(a), 0.001);
    }
    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // KT-04 | R-4.4
        Account a = yeniHesap("STANDARD", 1000.0);
        assertThrows(Exception.class,
                () -> accountService.transfer(a.getAccountNumber(), a.getAccountNumber(), 100.0));
        assertEquals(1000.0, bakiye(a), 0.001);
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        // KT-05 | R-4.5
        Account a = yeniHesap("STANDARD", 100.0);
        Account b = yeniHesap("STANDARD", 0.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.01));
        assertEquals(100.0, bakiye(a), 0.001);
        assertEquals(0.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_tamBakiye_basarili() {
        // KT-06 | R-4.5 (bakiyenin tamamı transfer edilebilir)
        Account a = yeniHesap("STANDARD", 100.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.0);
        assertEquals(0.0, bakiye(a), 0.001);
        assertEquals(100.0, bakiye(b), 0.001);
    }
    @Test
    void transfer_kaynakKapali_reddedilmeli() {
        // KT-07 | R-4.3
        Account a = yeniHesap("STANDARD", 0.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 10.0));
    }




    // ===================== EK TESTLER: ÇEKİM KURALLARI =====================

    @Test
    void withdraw_sifirMiktar_reddedilmeli() {
        // EP-10 | R-3.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.withdraw(h.getAccountNumber(), 0.0));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_negatifMiktar_reddedilmeli() {
        // EP-11 | R-3.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.withdraw(h.getAccountNumber(), -10.0));
        assertEquals(100.0, bakiye(h), 0.001);
    }
    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // EP-12 | R-3.3
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 50.0));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_kapaliHesap_reddedilmeli() {
        // EP-13 | R-3.3
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(Exception.class, () -> accountService.withdraw(h.getAccountNumber(), 10.0));
    }

    @Test
    void withdraw_gecerliMiktar_bakiyeDuser() {
        // EP-14 | R-3.6
        Account h = yeniHesap("STANDARD", 1000.0);
        accountService.withdraw(h.getAccountNumber(), 200.0);
        assertEquals(800.0, bakiye(h), 0.001);
    }



    // ===================== EK TESTLER: LİMİT KARAR TABLOSU =====================
    @Tag("hata")
    @Test
    void withdraw_premiumGunlukLimit_tam20000() {
        // KT-08 | R-3.5 | PREMIUM, 20.000 kabul
        Account h = yeniHesap("PREMIUM", 30000.0);
        accountService.withdraw(h.getAccountNumber(), 20000.0);
        assertEquals(10000.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_premiumGunlukLimitAsimi_20000_01() {
        // KT-09 | R-3.5 | PREMIUM, 20.000,01 reddedilir
        Account h = yeniHesap("PREMIUM", 30000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 20000.01));
        assertEquals(30000.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_premiumStandartLimitiAsabilir_6000() {
        // KT-10 | R-3.5 | PREMIUM 6.000 çekebilmeli (STANDARD limiti 5.000)
        Account h = yeniHesap("PREMIUM", 10000.0);
        accountService.withdraw(h.getAccountNumber(), 6000.0);
        assertEquals(4000.0, bakiye(h), 0.001);
    }

    @Test
    void transfer_gunlukCekimLimitineDahilDegil() {
        // KT-11 | R-4.8 | 6.000 transfer sonrası 5.000 çekim hâlâ yapılabilmeli
        Account a = yeniHesap("STANDARD", 20000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 6000.0);
        accountService.withdraw(a.getAccountNumber(), 5000.0);
        assertEquals(9000.0, bakiye(a), 0.001);
        assertEquals(6000.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        // KT-12 | R-4.1
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        assertThrows(Exception.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 0.0));
        assertEquals(1000.0, bakiye(a), 0.001);
        assertEquals(0.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_mevcutOlmayanHedef_reddedilmeli() {
        // KT-13 | R-4.2
        Account a = yeniHesap("STANDARD", 1000.0);
        assertThrows(Exception.class,
                () -> accountService.transfer(a.getAccountNumber(), "9999999999", 100.0));
        assertEquals(1000.0, bakiye(a), 0.001);
    }



    // ===================== EK TESTLER: İŞLEM KAYITLARI =====================

    @Test
    void deposit_basarili_successKaydiOlusur() {
        // EP-26 | R-2.6, Bölüm 6
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.deposit(h.getAccountNumber(), 50.0);
        var kayitlar = accountService.getTransactionHistory(h.getAccountNumber());
        assertEquals(1, kayitlar.size());
        assertEquals("DEPOSIT", String.valueOf(kayitlar.get(0).getType()));
        assertEquals("SUCCESS", String.valueOf(kayitlar.get(0).getStatus()));
        assertEquals(50.0, kayitlar.get(0).getAmount(), 0.001);
        assertEquals(150.0, kayitlar.get(0).getBalanceAfter(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_reddedilen_failedKaydiOlusur() {
        // EP-27 | R-2.7 | Rapor: H-11
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(Exception.class, () -> accountService.deposit(h.getAccountNumber(), 50.0));
        var kayitlar = accountService.getTransactionHistory(h.getAccountNumber());
        assertEquals(1, kayitlar.size());
        assertEquals("FAILED", String.valueOf(kayitlar.get(0).getStatus()));
        assertEquals(100.0, kayitlar.get(0).getBalanceAfter(), 0.001);
    }

    @Test
    void withdraw_basarili_successKaydiOlusur() {
        // EP-38 | R-3.7
        Account h = yeniHesap("STANDARD", 1000.0);
        accountService.withdraw(h.getAccountNumber(), 200.0);
        var kayitlar = accountService.getTransactionHistory(h.getAccountNumber());
        assertEquals(1, kayitlar.size());
        assertEquals("WITHDRAWAL", String.valueOf(kayitlar.get(0).getType()));
        assertEquals("SUCCESS", String.valueOf(kayitlar.get(0).getStatus()));
        assertEquals(800.0, kayitlar.get(0).getBalanceAfter(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_reddedilen_failedKaydiOlusur() {
        // EP-28 | R-3.8 | Rapor: H-11
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.withdraw(h.getAccountNumber(), 500.0));
        var kayitlar = accountService.getTransactionHistory(h.getAccountNumber());
        assertEquals(1, kayitlar.size());
        assertEquals("WITHDRAWAL", String.valueOf(kayitlar.get(0).getType()));
        assertEquals("FAILED", String.valueOf(kayitlar.get(0).getStatus()));
    }

    @Test
    void withdraw_failedDeneme_gunlukLimitiHarcamaz() {
        // KT-14 | Bölüm 3: başarısız denemeler limite dahil değil
        Account h = yeniHesap("STANDARD", 10000.0);
        assertThrows(Exception.class, () -> accountService.withdraw(h.getAccountNumber(), 6000.0));
        accountService.withdraw(h.getAccountNumber(), 5000.0);
        assertEquals(5000.0, bakiye(h), 0.001);
    }

    @Test
    void transfer_basarili_ikiKayitOlusur() {
        // KT-15 | R-4.7
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 300.0);
        var kaynak = accountService.getTransactionHistory(a.getAccountNumber());
        var hedef = accountService.getTransactionHistory(b.getAccountNumber());
        assertEquals(1, kaynak.size());
        assertEquals(1, hedef.size());
        assertEquals("TRANSFER", String.valueOf(kaynak.get(0).getType()));
        assertEquals(700.0, kaynak.get(0).getBalanceAfter(), 0.001);
        assertEquals(300.0, hedef.get(0).getBalanceAfter(), 0.001);
    }

    @Test
    void interest_basarili_interestKaydiOlusur() {
        // EP-39 | R-8.5 (12.000 TL: faiz 30,00, hata etkisi yok)
        Account h = yeniHesap("STANDARD", 12000.0);
        accountService.calculateInterest(h.getAccountNumber());
        var kayitlar = accountService.getTransactionHistory(h.getAccountNumber());
        assertEquals(1, kayitlar.size());
        assertEquals("INTEREST", String.valueOf(kayitlar.get(0).getType()));
        assertEquals(30.0, kayitlar.get(0).getAmount(), 0.001);
    }

    @Test
    void islemGecmisi_enYeniIlkSirada() {
        // EP-29 | R-9.3
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.deposit(h.getAccountNumber(), 100.0);
        accountService.deposit(h.getAccountNumber(), 200.0);
        var kayitlar = accountService.getTransactionHistory(h.getAccountNumber());
        assertEquals(200.0, kayitlar.get(0).getAmount(), 0.001);
        assertEquals(100.0, kayitlar.get(1).getAmount(), 0.001);
    }

    @Test
    void islemGecmisi_yeniHesap_bosListe() {
        // EP-40 | R-9.4
        Account h = yeniHesap("STANDARD", 100.0);
        assertEquals(0, accountService.getTransactionHistory(h.getAccountNumber()).size());
    }

    @Test
    void islemGecmisi_dondurulmusHesapta_sorgulanabilir() {
        // EP-41 | R-9.4 (durum sorgulamayı engellemez)
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.deposit(h.getAccountNumber(), 10.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertEquals(1, accountService.getTransactionHistory(h.getAccountNumber()).size());
    }

    @Test
    void islemGecmisi_olmayanHesap_reddedilmeli() {
        // EP-30 | R-9.1
        assertThrows(Exception.class,
                () -> accountService.getTransactionHistory("9999999999"));
    }

    // ===================== EK TESTLER: OLMAYAN HESAP VE EKLER =====================

    @Test
    void deposit_olmayanHesap_reddedilmeli() {
        // EP-42 | R-2.1
        assertThrows(Exception.class,
                () -> accountService.deposit("9999999999", 100.0));
    }

    @Test
    void deposit_nullTutar_reddedilmeli() {
        // EP-43 | R-2.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.deposit(h.getAccountNumber(), null));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_premiumLimitiAsmayanStandartLimiti_20000() {
        // KT-16 | R-2.4 (PREMIUM, STANDARD limitinin üstünde kabul edilmeli)
        Account h = yeniHesap("PREMIUM", 0.0);
        accountService.deposit(h.getAccountNumber(), 20000.0);
        assertEquals(20000.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_olmayanHesap_reddedilmeli() {
        // EP-44 | R-3.1
        assertThrows(Exception.class,
                () -> accountService.withdraw("9999999999", 100.0));
    }

    @Test
    void withdraw_nullTutar_reddedilmeli() {
        // EP-45 | R-3.2
        Account h = yeniHesap("STANDARD", 100.0);
        assertThrows(Exception.class, () -> accountService.withdraw(h.getAccountNumber(), null));
        assertEquals(100.0, bakiye(h), 0.001);
    }

    @Test
    void transfer_olmayanKaynak_reddedilmeli() {
        // KT-17 | R-4.2
        Account b = yeniHesap("STANDARD", 0.0);
        assertThrows(Exception.class,
                () -> accountService.transfer("9999999999", b.getAccountNumber(), 100.0));
        assertEquals(0.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_negatifTutar_reddedilmeli() {
        // KT-18 | R-4.1
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        assertThrows(Exception.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), -5.0));
        assertEquals(1000.0, bakiye(a), 0.001);
    }

    @Tag("hata")
    @Test
    void transfer_hedefKapali_reddedilmeli() {
        // KT-19 | R-4.3 | Rapor: H-06 (hedef durumu hiç kontrol edilmiyor)
        Account a = yeniHesap("STANDARD", 1000.0);
        Account b = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(b.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.0));
        assertEquals(1000.0, bakiye(a), 0.001);
    }

    @Test
    void freeze_olmayanHesap_reddedilmeli() {
        // ST-12 | R-5.1
        assertThrows(Exception.class, () -> accountService.freezeAccount("9999999999"));
    }

    @Test
    void close_olmayanHesap_reddedilmeli() {
        // ST-13 | R-7.1
        assertThrows(Exception.class, () -> accountService.closeAccount("9999999999"));
    }

    @Test
    void interest_olmayanHesap_reddedilmeli() {
        // EP-46 | R-8.1
        assertThrows(Exception.class, () -> accountService.calculateInterest("9999999999"));
    }

    @Tag("hata")
    @Test
    void withdraw_kapaliHesap_durumHatasiVermeli() {
        // EP-13b | R-3.3 | Rapor: H-08 (EP-13 yetersiz bakiye yüzünden yanlış sebeple geçiyordu)
        Account h = yeniHesap("STANDARD", 100.0);
        accountService.closeAccount(h.getAccountNumber()); // H-04 nedeniyle bakiyeli hesap kapanabiliyor
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 50.0));
    }

    // ===================== EK TESTLER: HESAP AÇMA =====================

    @Test
    void createAccount_nullIsim_reddedilmeli() {
        // EP-15 | R-1.1
        assertThrows(Exception.class,
                () -> accountService.createAccount(null, "STANDARD", 100.0));
    }

    @Test
    void createAccount_kucukHarfTur_reddedilmeli() {
        // EP-16 | R-1.2 (birebir eşleşme, büyük harf)
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", "standard", 100.0));
    }

    @Test
    void createAccount_sifirBaslangicBakiyesi_kabulEdilir() {
        // BVA-13 | R-1.4 (0 kabul edilir)
        Account h = yeniHesap("STANDARD", 0.0);
        assertEquals(0.0, bakiye(h), 0.001);
    }

    @Test
    void createAccount_yeniHesapAktif() {
        // EP-17 | R-1.6
        Account h = yeniHesap("STANDARD", 100.0);
        assertEquals("ACTIVE", durum(h));
    }

    @Test
    void createAccount_hesapNumarasiFormatiVeBenzersizligi() {
        // EP-18 | R-1.5 (10 hane, ilk hane 0 değil, benzersiz)
        java.util.Set<String> numaralar = new java.util.HashSet<>();
        for (int i = 0; i < 50; i++) {
            String no = yeniHesap("STANDARD", 0.0).getAccountNumber();
            assertEquals(true, no.matches("[1-9][0-9]{9}"), "Hatalı numara: " + no);
            numaralar.add(no);
        }
        assertEquals(50, numaralar.size());
    }

    @Test
    void createAccount_bosStringIsim_reddedilmeli() {
        // EP-19 | R-1.1
        assertThrows(Exception.class,
                () -> accountService.createAccount("", "STANDARD", 100.0));
    }

    @Test
    void createAccount_nullHesapTuru_reddedilmeli() {
        // EP-20 | R-1.2
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", null, 100.0));
    }

    @Test
    void createAccount_karisikHarfliTur_reddedilmeli() {
        // EP-21 | R-1.2 (büyük harf, birebir eşleşme)
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", "Standard", 100.0));
    }

    @Test
    void createAccount_boslukluTur_reddedilmeli() {
        // EP-22 | R-1.2
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", " PREMIUM", 100.0));
    }

    @Test
    void createAccount_nullBaslangicBakiyesi_sifirOlmali() {
        // EP-23 | R-1.3
        Account h = accountService.createAccount("Ali", "STANDARD", (Double) null);
        assertEquals(0.0, bakiye(h), 0.001);
    }

    @Test
    void createAccount_hesapNumarasiFormati_300Hesap() {
        // BVA-14 | R-1.5 (10 hane, ilk hane 0 değil; nadir hataları yakalamak için çok hesap)
        for (int i = 0; i < 300; i++) {
            String no = yeniHesap("STANDARD", 0.0).getAccountNumber();
            assertEquals(true, no.matches("[1-9][0-9]{9}"), "Hatalı numara: " + no);
        }
    }

    @Test
    void createAccount_eszamanliAcilis_benzersizNumara() throws Exception {
        // EP-24 | R-1.5 (eşzamanlı isteklerde de benzersiz)
        int adet = 50;
        java.util.concurrent.ExecutorService havuz = java.util.concurrent.Executors.newFixedThreadPool(10);
        java.util.List<java.util.concurrent.Future<String>> sonuclar = new java.util.ArrayList<>();
        for (int i = 0; i < adet; i++) {
            sonuclar.add(havuz.submit(() -> yeniHesap("STANDARD", 0.0).getAccountNumber()));
        }
        java.util.Set<String> numaralar = new java.util.HashSet<>();
        for (java.util.concurrent.Future<String> f : sonuclar) {
            numaralar.add(f.get());
        }
        havuz.shutdown();
        assertEquals(adet, numaralar.size());
    }

    @Test
    void createAccount_acilistaIslemKaydiOlusmamali() {
        // EP-25 | R-1.7
        Account h = yeniHesap("STANDARD", 500.0);
        assertEquals(0, accountService.getTransactionHistory(h.getAccountNumber()).size());
    }
    // ===================== EK TESTLER: FAİZ (R-8.x) =====================

    @Tag("hata")
    @Test
    void interest_standart1000_2_50Faiz() {
        // EP-31 | R-8.2, R-8.3 | Rapor: H-10 | 1000 * 0,03 / 12 = 2,50
        Account h = yeniHesap("STANDARD", 1000.0);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(1002.50, bakiye(h), 0.001);
    }

    @Tag("hata")
    @Test
    void interest_premium1000_4_17Faiz() {
        // EP-32 | R-8.2, R-8.3 | Rapor: H-10 | 1000 * 0,05 / 12 = 4,17
        Account h = yeniHesap("PREMIUM", 1000.0);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(1004.17, bakiye(h), 0.001);
    }

    @Test
    void interest_standart12000_30Faiz() {
        // EP-33 | R-8.2 | 12000 * 0,03 / 12 = 30,00
        Account h = yeniHesap("STANDARD", 12000.0);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(12030.00, bakiye(h), 0.001);
    }

    @Tag("hata")
    @Test
    void interest_premium2500_50_10_42Faiz() {
        // EP-34 | R-8.2, R-8.3 | Rapor: H-10 | 2500,50 * 0,05 / 12 = 10,42
        Account h = yeniHesap("PREMIUM", 2500.50);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(2510.92, bakiye(h), 0.001);
    }

    @Test
    void interest_sifirBakiye_faizSifir() {
        // EP-35 | R-8.2
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(0.0, bakiye(h), 0.001);
    }

    @Test
    void interest_dondurulmusHesap_reddedilmeli() {
        // EP-36 | R-8.1
        Account h = yeniHesap("STANDARD", 1000.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(h.getAccountNumber()));
        assertEquals(1000.0, bakiye(h), 0.001);
    }

    @Test
    void interest_kapaliHesap_reddedilmeli() {
        // EP-37 | R-8.1
        Account h = yeniHesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(h.getAccountNumber()));
    }
}
