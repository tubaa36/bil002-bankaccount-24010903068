package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * hesap_acma.feature icin adim tanimlari.
 */
public class HesapAcmaAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @When("{string} adına {word} türünde {double} TL bakiyeli hesap açılır")
    public void hesapAcilir(String ad, String tur, double bakiye) {
        hesap = accountService.createAccount(ad, tur, bakiye);
    }

    @When("{string} adına {word} türünde bakiyesiz hesap açılır")
    public void bakiyesizHesapAcilir(String ad, String tur) {
        hesap = accountService.createAccount(ad, tur, null);
    }

    @When("{string} adına {word} türünde {double} TL bakiyeli hesap açılmaya çalışılır")
    public void hesapAcilmayaCalisilir(String ad, String tur, double bakiye) {
        try {
            hesap = accountService.createAccount(ad, tur, bakiye);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("açılan hesap {word} durumunda olmalı")
    public void acilanHesapDurumuOlmali(String beklenen) {
        assertEquals(AccountStatus.valueOf(beklenen), hesap.getStatus());
    }

    @Then("açılan hesabın bakiyesi {double} TL olmalı")
    public void acilanHesapBakiyesiOlmali(double beklenen) {
        assertEquals(beklenen, hesap.getBalance(), 0.001);
    }

    @Then("açılan hesabın numarası 10 haneli ve ilk hanesi sıfırdan farklı olmalı")
    public void hesapNumarasiFormatiDogruOlmali() {
        String numara = hesap.getAccountNumber();
        assertTrue(numara.matches("[1-9][0-9]{9}"), "Hesap numarası biçimi hatalı: " + numara);
    }

    @Then("açılan hesap için işlem kaydı bulunmamalı")
    public void islemKaydiBulunmamali() {
        int kayitSayisi = accountService.getTransactionHistory(hesap.getAccountNumber()).size();
        assertEquals(0, kayitSayisi);
    }

    @Then("hesap açma işlemi reddedilmeli")
    public void hesapAcmaReddedilmeli() {
        assertNotNull(yakalananHata, "Hesap açmanın reddedilmesi bekleniyordu ama başarılı oldu");
    }
}
