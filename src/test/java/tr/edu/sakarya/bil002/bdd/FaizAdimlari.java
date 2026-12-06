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
 * faiz.feature icin adim tanimlari.
 */
public class FaizAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private double oncekiBakiye;
    private Exception yakalananHata;

    @Given("{double} TL bakiyeli bir {word} hesap vardır")
    public void hesapVardir(double bakiye, String tur) {
        hesap = accountService.createAccount("Faiz Musteri", tur, bakiye);
    }

    @Given("{double} TL bakiyeli dondurulmuş bir hesap vardır")
    public void dondurulmusHesapVardir(double bakiye) {
        hesap = accountService.createAccount("Faiz Musteri", "STANDARD", bakiye);
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesaba aylık faiz uygulanır")
    public void faizUygulanir() {
        accountService.calculateInterest(hesap.getAccountNumber());
    }

    @When("hesaba aylık faiz uygulanmaya çalışılır")
    public void faizDenenir() {
        oncekiBakiye = guncelBakiye();
        try {
            accountService.calculateInterest(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("yeni bakiye {double} TL olmalı")
    public void yeniBakiyeOlmali(double beklenen) {
        assertEquals(beklenen, guncelBakiye(), 0.001);
    }

    @Then("faiz işlemi geçmişe SUCCESS olarak kaydedilmeli")
    public void faizKaydiBulunmali() {
        boolean varMi = accountService.getTransactionHistory(hesap.getAccountNumber()).stream()
                .anyMatch(t -> t.getType() == TransactionType.INTEREST
                        && t.getStatus() == TransactionStatus.SUCCESS);
        assertTrue(varMi, "Geçmişte SUCCESS durumunda INTEREST kaydı bulunamadı");
    }

    @Then("faiz işlemi reddedilmeli")
    public void faizReddedilmeli() {
        assertNotNull(yakalananHata, "Faizin reddedilmesi bekleniyordu ama uygulandı");
    }

    @Then("hesabın bakiyesi faiz denemesinden önceki gibi kalmalı")
    public void bakiyeAyniKalmali() {
        assertEquals(oncekiBakiye, guncelBakiye(), 0.001);
    }

    private double guncelBakiye() {
        return accountService.getAccount(hesap.getAccountNumber()).getBalance();
    }
}
