package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * para_cekme.feature icin adim tanimlari.
 */
public class ParaCekmeAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private double oncekiBakiye;
    private Exception yakalananHata;

    @Given("bakiyesi {int} TL olan aktif bir {word} hesap vardır")
    public void aktifHesapVardir(int bakiye, String tur) {
        hesap = accountService.createAccount("Bdd Musteri", tur, (double) bakiye);
    }

    @Given("bakiyesi {int} TL olan dondurulmuş bir hesap vardır")
    public void dondurulmusHesapVardir(int bakiye) {
        hesap = accountService.createAccount("Bdd Musteri", "STANDARD", (double) bakiye);
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesaptan {int} TL çekilir")
    public void hesaptanParaCekilir(int tutar) {
        accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
    }

    @When("hesaptan {int} TL çekilmeye çalışılır")
    public void hesaptanParaCekilmeyeCalisilir(int tutar) {
        oncekiBakiye = guncelBakiye();
        try {
            accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("hesap bakiyesi {int} TL olmalı")
    public void hesapBakiyesiOlmali(int beklenen) {
        assertEquals(beklenen, guncelBakiye(), 0.001);
    }

    @Then("hesap bakiyesi değişmemeli")
    public void hesapBakiyesiDegismemeli() {
        assertEquals(oncekiBakiye, guncelBakiye(), 0.001);
    }

    @Then("çekim işlemi reddedilmeli")
    public void cekimReddedilmeli() {
        assertNotNull(yakalananHata, "Çekimin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("işlem geçmişinde {word} durumunda bir {word} kaydı bulunmalı")
    public void gecmisteKayitBulunmali(String durum, String tip) {
        TransactionStatus beklenenDurum = TransactionStatus.valueOf(durum);
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(hesap.getAccountNumber()).stream()
                .anyMatch(t -> t.getStatus() == beklenenDurum && t.getType() == beklenenTip);
        assertTrue(varMi, "İşlem geçmişinde " + durum + " durumunda " + tip + " kaydı bulunamadı");
    }

    private double guncelBakiye() {
        return accountService.getAccount(hesap.getAccountNumber()).getBalance();
    }
}
