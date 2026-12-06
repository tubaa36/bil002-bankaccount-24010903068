package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * hesap_durumu.feature icin adim tanimlari.
 * Olaylar: DONDUR (freeze), COZ (unfreeze), KAPAT (close).
 */
public class HesapDurumuAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("durumu {word} ve bakiyesi {int} TL olan bir hesap vardır")
    public void hesapVardir(String durum, int bakiye) {
        hesap = accountService.createAccount("Durum Musteri", "STANDARD", (double) bakiye);
        if ("FROZEN".equals(durum)) {
            accountService.freezeAccount(hesap.getAccountNumber());
        } else if ("CLOSED".equals(durum)) {
            accountService.closeAccount(hesap.getAccountNumber());
        }
    }

    @When("hesap için {word} işlemi yapılır")
    public void islemYapilir(String olay) {
        olayUygula(olay);
    }

    @When("hesap için {word} işlemi yapılmaya çalışılır")
    public void islemDenenir(String olay) {
        try {
            olayUygula(olay);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("hesap durumu {word} olmalı")
    public void hesapDurumuOlmali(String beklenen) {
        AccountStatus gercek = accountService.getAccount(hesap.getAccountNumber()).getStatus();
        assertEquals(AccountStatus.valueOf(beklenen), gercek);
    }

    @Then("durum değiştirme işlemi reddedilmeli")
    public void islemReddedilmeli() {
        assertNotNull(yakalananHata, "İşlemin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("hesabın bakiyesi {int} TL olarak korunmalı")
    public void bakiyeKorunmali(int beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    private void olayUygula(String olay) {
        String no = hesap.getAccountNumber();
        if ("DONDUR".equals(olay)) {
            accountService.freezeAccount(no);
        } else if ("COZ".equals(olay)) {
            accountService.unfreezeAccount(no);
        } else if ("KAPAT".equals(olay)) {
            accountService.closeAccount(no);
        } else {
            throw new IllegalArgumentException("Bilinmeyen olay: " + olay);
        }
    }
}