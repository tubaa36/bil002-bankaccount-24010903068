package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Beyaz kutu testleri: AccountService kaynak kodu incelenerek her if/else dalı
 * ve her koşul için yazıldı. Her testin başındaki yorum, hangi dalı kapsadığını
 * gösterir. Hata etiketli testler, koddaki kasıtlı bir hatayı yakalar.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    // Her testte yeni hesap açmak için yardımcı metot
    private Account hesap(String tur, double bakiye) {
        return accountService.createAccount("Beyaz Kutu", tur, bakiye);
    }

    private double bakiye(Account hesap) {
        return accountService.getAccount(hesap.getAccountNumber()).getBalance();
    }

    private String durum(Account hesap) {
        return String.valueOf(accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    // ===================== createAccount =====================

    @Test
    void createAccount_isimNull_hataFirlatir() {
        // WB-01 | ownerName == null -> doğru
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 100.0));
    }

    @Test
    void createAccount_isimBosluk_hataFirlatir() {
        // WB-02 | ownerName == null yanlış, isBlank() doğru
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 100.0));
    }

    @Test
    void createAccount_gecersizTur_hataFirlatir() {
        // WB-03 | !STANDARD.equals(tur) doğru ve !PREMIUM.equals(tur) doğru
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", "GOLD", 100.0));
    }

    @Test
    void createAccount_turNull_hataFirlatir() {
        // WB-04 | tür null: iki equals da yanlış döner, iki koşul da doğru
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", null, 100.0));
    }

    @Test
    void createAccount_standartTur_bakiyeVerilmis() {
        // WB-05 | !STANDARD.equals(tur) yanlış; initialBalance != null doğru
        Account h = accountService.createAccount("Ali", "STANDARD", 250.0);
        assertEquals(250.0, bakiye(h), 0.001);
    }

    @Test
    void createAccount_premiumTur_bakiyeNull() {
        // WB-06 | !PREMIUM.equals(tur) yanlış; initialBalance != null yanlış (0.0 olur)
        Account h = accountService.createAccount("Ali", "PREMIUM", (Double) null);
        assertEquals(0.0, bakiye(h), 0.001);
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_eksikDal() {
        // WB-07 | initialBalance < 0 kontrolü kodda hiç yok (eksik dal) | Rapor: H-02
        assertThrows(Exception.class,
                () -> accountService.createAccount("Ali", "STANDARD", -1.0));
    }

    // ===================== deposit =====================

    @Test
    void deposit_tutarNull_hataFirlatir() {
        // WB-08 | amount == null -> doğru
        Account h = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(h.getAccountNumber(), null));
    }

    @Test
    void deposit_negatifTutar_hataFirlatir() {
        // WB-09 | amount == null yanlış, amount < 0 doğru
        Account h = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(h.getAccountNumber(), -50.0));
    }

    @Tag("hata")
    @Test
    void deposit_sifirTutar_hataFirlatmali() {
        // WB-10 | koşul "amount < 0" yazılmış, olması gereken "amount <= 0" | Rapor: H-01
        Account h = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(h.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_standartHesap_gecerliTutar() {
        // WB-11 | iki koşul da yanlış; limit ternary: STANDARD kolu; amount > limit yanlış
        Account h = hesap("STANDARD", 100.0);
        accountService.deposit(h.getAccountNumber(), 500.0);
        assertEquals(600.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_premiumHesap_standartLimitiAsanTutar() {
        // WB-12 | limit ternary: PREMIUM kolu; amount > limit yanlış
        Account h = hesap("PREMIUM", 0.0);
        accountService.deposit(h.getAccountNumber(), 20000.0);
        assertEquals(20000.0, bakiye(h), 0.001);
    }

    @Test
    void deposit_standartLimitAsimi_hataFirlatir() {
        // WB-13 | amount > limit -> doğru
        Account h = hesap("STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(h.getAccountNumber(), 10000.01));
    }

    @Test
    void deposit_dondurulmusHesap_hataFirlatir() {
        // WB-14 | requireActive: durum != ACTIVE -> doğru
        Account h = hesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(h.getAccountNumber(), 50.0));
    }

    // ===================== withdraw =====================

    @Test
    void withdraw_tutarNull_hataFirlatir() {
        // WB-15 | amount == null -> doğru
        Account h = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(h.getAccountNumber(), null));
    }

    @Test
    void withdraw_sifirTutar_hataFirlatir() {
        // WB-16 | amount == null yanlış, amount <= 0 doğru
        Account h = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 0.0));
    }

    @Test
    void withdraw_bakiyedenFazlaTutar_hataFirlatir() {
        // WB-17 | ensureSufficientBalance: amount >= bakiye -> doğru (tutar bakiyeden büyük)
        Account h = hesap("STANDARD", 100.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 500.0));
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // WB-18 | koşul "amount >= bakiye" yazılmış, olması gereken "amount > bakiye" | Rapor: H-03
        Account h = hesap("STANDARD", 1000.0);
        accountService.withdraw(h.getAccountNumber(), 1000.0);
        assertEquals(0.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_gecerliTutar_bakiyeDuser() {
        // WB-19 | yetersiz bakiye yanlış; günlük limit kontrolü geçer
        Account h = hesap("STANDARD", 1000.0);
        accountService.withdraw(h.getAccountNumber(), 200.0);
        assertEquals(800.0, bakiye(h), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_hataFirlatmali() {
        // WB-20 | withdraw içinde requireActive çağrısı hiç yok (eksik kontrol) | Rapor: H-08
        Account h = hesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 50.0));
    }

    @Test
    void withdraw_standartLimitAsimi_hataFirlatir() {
        // WB-21 | STANDARD kolu: toplam > 5.000 -> doğru
        Account h = hesap("STANDARD", 10000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 5000.01));
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        // WB-22 | STANDARD kolu: toplam > 5.000 yanlış (tam 5.000), sonra doğru (+0,01)
        Account h = hesap("STANDARD", 10000.0);
        accountService.withdraw(h.getAccountNumber(), 3000.0);
        accountService.withdraw(h.getAccountNumber(), 2000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 0.01));
        assertEquals(5000.0, bakiye(h), 0.001);
    }

    @Test
    void withdraw_premiumLimitAsimi_hataFirlatir() {
        // WB-23 | PREMIUM kolu: toplam >= 20.000 -> doğru (20.000,01)
        Account h = hesap("PREMIUM", 30000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(h.getAccountNumber(), 20000.01));
    }

    @Test
    void withdraw_premiumLimitAltinda_basarili() {
        // WB-24 | PREMIUM kolu: toplam >= 20.000 -> yanlış
        Account h = hesap("PREMIUM", 30000.0);
        accountService.withdraw(h.getAccountNumber(), 10000.0);
        assertEquals(20000.0, bakiye(h), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        // WB-25 | PREMIUM kolu: koşul "toplam >= 20.000" yazılmış, olması gereken ">" | Rapor: H-09
        Account h = hesap("PREMIUM", 30000.0);
        accountService.withdraw(h.getAccountNumber(), 10000.0);
        accountService.withdraw(h.getAccountNumber(), 10000.0);
        assertEquals(10000.0, bakiye(h), 0.001);
    }

    // ===================== transfer =====================

    @Test
    void transfer_tutarNull_hataFirlatir() {
        // WB-26 | amount == null -> doğru
        Account a = hesap("STANDARD", 1000.0);
        Account b = hesap("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), null));
    }

    @Test
    void transfer_sifirTutar_hataFirlatir() {
        // WB-27 | amount == null yanlış, amount <= 0 doğru
        Account a = hesap("STANDARD", 1000.0);
        Account b = hesap("STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 0.0));
    }

    @Test
    void transfer_yetersizBakiye_hataFirlatir() {
        // WB-28 | kaynak bakiye < amount -> doğru
        Account a = hesap("STANDARD", 100.0);
        Account b = hesap("STANDARD", 0.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.01));
        assertEquals(100.0, bakiye(a), 0.001);
    }

    @Test
    void transfer_basarili_ikiBakiyeDegisir() {
        // WB-29 | bütün kontroller yanlış, transfer tamamlanır
        Account a = hesap("STANDARD", 1000.0);
        Account b = hesap("STANDARD", 0.0);
        accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 300.0);
        assertEquals(700.0, bakiye(a), 0.001);
        assertEquals(300.0, bakiye(b), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_hataFirlatir() {
        // WB-30 | validateTransferParties: kaynak durumu != ACTIVE -> doğru
        Account a = hesap("STANDARD", 1000.0);
        Account b = hesap("STANDARD", 0.0);
        accountService.freezeAccount(a.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_hataFirlatmali() {
        // WB-31 | validateTransferParties yalnızca kaynağı kontrol ediyor, hedef kontrolü yok | Rapor: H-06
        Account a = hesap("STANDARD", 1000.0);
        Account b = hesap("STANDARD", 0.0);
        accountService.freezeAccount(b.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(a.getAccountNumber(), b.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_hataFirlatmali() {
        // WB-32 | kaynak == hedef kontrolü kodda hiç yok (eksik dal) | Rapor: H-05
        Account a = hesap("STANDARD", 1000.0);
        assertThrows(Exception.class,
                () -> accountService.transfer(a.getAccountNumber(), a.getAccountNumber(), 100.0));
    }

    // ===================== freeze / unfreeze / close =====================

    @Test
    void freeze_kapaliHesap_hataFirlatir() {
        // WB-33 | freezeAccount: durum == CLOSED -> doğru
        Account h = hesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(h.getAccountNumber()));
    }

    @Test
    void freeze_aktifHesap_dondurulur() {
        // WB-34 | freezeAccount: durum == CLOSED -> yanlış
        Account h = hesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertEquals("FROZEN", durum(h));
    }

    @Tag("hata")
    @Test
    void freeze_zatenDondurulmus_hataFirlatmali() {
        // WB-35 | freezeAccount yalnızca CLOSED'u kontrol ediyor, FROZEN kontrolü yok | Rapor: H-07
        Account h = hesap("STANDARD", 0.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(h.getAccountNumber()));
    }

    @Test
    void unfreeze_aktifHesap_hataFirlatir() {
        // WB-36 | unfreezeAccount: durum != FROZEN -> doğru
        Account h = hesap("STANDARD", 0.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(h.getAccountNumber()));
    }

    @Test
    void unfreeze_dondurulmusHesap_aktifOlur() {
        // WB-37 | unfreezeAccount: durum != FROZEN -> yanlış
        Account h = hesap("STANDARD", 100.0);
        accountService.freezeAccount(h.getAccountNumber());
        accountService.unfreezeAccount(h.getAccountNumber());
        assertEquals("ACTIVE", durum(h));
    }

    @Test
    void close_kapaliHesap_hataFirlatir() {
        // WB-38 | closeAccount: durum == CLOSED -> doğru
        Account h = hesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(h.getAccountNumber()));
    }

    @Test
    void close_sifirBakiyeliHesap_kapanir() {
        // WB-39 | closeAccount: durum == CLOSED -> yanlış
        Account h = hesap("STANDARD", 0.0);
        accountService.closeAccount(h.getAccountNumber());
        assertEquals("CLOSED", durum(h));
    }

    @Tag("hata")
    @Test
    void close_bakiyeliHesap_hataFirlatmali() {
        // WB-40 | closeAccount içinde bakiye == 0 kontrolü kodda hiç yok (eksik dal) | Rapor: H-04
        Account h = hesap("STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(h.getAccountNumber()));
        assertEquals("ACTIVE", durum(h));
    }

    // ===================== calculateInterest =====================

    @Tag("hata")
    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // WB-41 | oran ternary: STANDARD kolu | longValue() kuruşları atıyor, tam sayı bölmesi var | Rapor: H-10
        // 1000,99 * 0,03 / 12 = 2,502475 -> 2,50 -> yeni bakiye 1003,49
        Account h = hesap("STANDARD", 1000.99);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(1003.49, bakiye(h), 0.001);
    }

    @Tag("hata")
    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // WB-42 | oran ternary: PREMIUM kolu | aynı aritmetik hatası | Rapor: H-10
        // 1000,99 * 0,05 / 12 = 4,170792 -> 4,17 -> yeni bakiye 1005,16
        Account h = hesap("PREMIUM", 1000.99);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(1005.16, bakiye(h), 0.001);
    }

    @Test
    void calculateInterest_standart12000_oranUcYuzde() {
        // WB-43 | oran ternary: STANDARD kolu (tam sayı bölmesi bu değerde sonucu bozmaz)
        Account h = hesap("STANDARD", 12000.0);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(12030.0, bakiye(h), 0.001);
    }

    @Test
    void calculateInterest_premium12000_oranBesYuzde() {
        // WB-44 | oran ternary: PREMIUM kolu (tam sayı bölmesi bu değerde sonucu bozmaz)
        Account h = hesap("PREMIUM", 12000.0);
        accountService.calculateInterest(h.getAccountNumber());
        assertEquals(12050.0, bakiye(h), 0.001);
    }

    @Test
    void calculateInterest_dondurulmusHesap_hataFirlatir() {
        // WB-45 | requireActive: durum != ACTIVE -> doğru
        Account h = hesap("STANDARD", 1000.0);
        accountService.freezeAccount(h.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(h.getAccountNumber()));
    }

    // ===================== sorgulama metotları =====================

    @Test
    void findAccount_varOlanHesap_doluDoner() {
        // WB-46 | Optional dolu
        Account h = hesap("STANDARD", 100.0);
        assertTrue(accountService.findAccount(h.getAccountNumber()).isPresent());
    }

    @Test
    void findAccount_olmayanHesap_bosDoner() {
        // WB-47 | Optional boş
        assertTrue(accountService.findAccount("9999999999").isEmpty());
    }

    @Test
    void getAccount_olmayanHesap_hataFirlatir() {
        // WB-48 | orElseThrow dalı
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccount("9999999999"));
    }

    @Test
    void getAllAccounts_olusturulanHesapListedeVar() {
        // WB-49 | getAllAccounts
        Account h = hesap("STANDARD", 100.0);
        boolean var = accountService.getAllAccounts().stream()
                .anyMatch(a -> a.getAccountNumber().equals(h.getAccountNumber()));
        assertTrue(var);
    }

    @Test
    void getTransactionHistory_olmayanHesap_hataFirlatir() {
        // WB-50 | getTransactionHistory içindeki getAccount çağrısı
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getTransactionHistory("9999999999"));
    }
}
