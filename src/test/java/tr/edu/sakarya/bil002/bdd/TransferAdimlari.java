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
 * transfer.feature icin adim tanimlari.
 */
public class TransferAdimlari {

    @Autowired
    private AccountService accountService;

    private Account gonderen;
    private Account alici;
    private double oncekiGonderen;
    private double oncekiAlici;
    private Exception yakalananHata;

    @Given("aktif bir gönderen hesapta {int} TL vardır")
    public void aktifGonderenVardir(int bakiye) {
        gonderen = accountService.createAccount("Gonderen Musteri", "STANDARD", (double) bakiye);
    }

    @Given("dondurulmuş bir gönderen hesapta {int} TL vardır")
    public void dondurulmusGonderenVardir(int bakiye) {
        gonderen = accountService.createAccount("Gonderen Musteri", "STANDARD", (double) bakiye);
        accountService.freezeAccount(gonderen.getAccountNumber());
    }

    @Given("aktif bir alıcı hesapta {int} TL vardır")
    public void aktifAliciVardir(int bakiye) {
        alici = accountService.createAccount("Alici Musteri", "STANDARD", (double) bakiye);
    }

    @Given("dondurulmuş bir alıcı hesapta {int} TL vardır")
    public void dondurulmusAliciVardir(int bakiye) {
        alici = accountService.createAccount("Alici Musteri", "STANDARD", (double) bakiye);
        accountService.freezeAccount(alici.getAccountNumber());
    }

    @When("gönderenden alıcıya {int} TL transfer edilir")
    public void transferEdilir(int tutar) {
        accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), (double) tutar);
    }

    @When("gönderenden alıcıya {int} TL transfer edilmeye çalışılır")
    public void transferDenenir(int tutar) {
        deneme(alici.getAccountNumber(), tutar);
    }

    @When("gönderenden kendisine {int} TL transfer edilmeye çalışılır")
    public void kendineTransferDenenir(int tutar) {
        deneme(gonderen.getAccountNumber(), tutar);
    }

    @When("gönderenden olmayan bir hesaba {int} TL transfer edilmeye çalışılır")
    public void olmayanHesabaTransferDenenir(int tutar) {
        deneme("0000000000", tutar);
    }

    @When("gönderen hesaptan {int} TL çekilir")
    public void gonderendenParaCekilir(int tutar) {
        accountService.withdraw(gonderen.getAccountNumber(), (double) tutar);
    }

    @Then("gönderen hesabın bakiyesi {int} TL olmalı")
    public void gonderenBakiyesiOlmali(int beklenen) {
        assertEquals(beklenen, bakiye(gonderen), 0.001);
    }

    @Then("alıcı hesabın bakiyesi {int} TL olmalı")
    public void aliciBakiyesiOlmali(int beklenen) {
        assertEquals(beklenen, bakiye(alici), 0.001);
    }

    @Then("gönderen hesabın bakiyesi değişmemeli")
    public void gonderenBakiyesiDegismemeli() {
        assertEquals(oncekiGonderen, bakiye(gonderen), 0.001);
    }

    @Then("alıcı hesabın bakiyesi değişmemeli")
    public void aliciBakiyesiDegismemeli() {
        assertEquals(oncekiAlici, bakiye(alici), 0.001);
    }

    @Then("transfer reddedilmeli")
    public void transferReddedilmeli() {
        assertNotNull(yakalananHata, "Transferin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("her iki hesapta da SUCCESS durumunda bir TRANSFER kaydı bulunmalı")
    public void ikiHesaptaKayitBulunmali() {
        assertTrue(kayitVarMi(gonderen), "Gönderen hesapta TRANSFER kaydı yok");
        assertTrue(kayitVarMi(alici), "Alıcı hesapta TRANSFER kaydı yok");
    }

    private void deneme(String hedefHesapNo, int tutar) {
        oncekiGonderen = bakiye(gonderen);
        if (alici != null) {
            oncekiAlici = bakiye(alici);
        }
        try {
            accountService.transfer(gonderen.getAccountNumber(), hedefHesapNo, (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    private double bakiye(Account hesap) {
        return accountService.getAccount(hesap.getAccountNumber()).getBalance();
    }

    private boolean kayitVarMi(Account hesap) {
        return accountService.getTransactionHistory(hesap.getAccountNumber()).stream()
                .anyMatch(t -> t.getType() == TransactionType.TRANSFER
                        && t.getStatus() == TransactionStatus.SUCCESS);
    }
}
