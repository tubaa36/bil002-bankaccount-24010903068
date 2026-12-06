package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

/**
 * Entegrasyon testleri: HTTP katmanindan veritabanina kadar tum akisi test eder.
 * Endpoint ve durum kodlari icin docs/API.md belgesine bakin.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // ---------- POST /api/accounts ----------

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        String govde = "{\"ownerName\":\"Ali Veli\",\"accountType\":\"STANDARD\",\"initialBalance\":1000}";

        postJson("/api/accounts", govde)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value(matchesPattern("[1-9][0-9]{9}")))
                .andExpect(jsonPath("$.ownerName").value("Ali Veli"))
                .andExpect(jsonPath("$.balance").value(1000.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.accountType").value("STANDARD"));
    }

    @Test
    void createAccount_bakiyesiz_sifirBakiyeli201Donmeli() throws Exception {
        String govde = "{\"ownerName\":\"Ali Veli\",\"accountType\":\"PREMIUM\"}";

        postJson("/api/accounts", govde)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.accountType").value("PREMIUM"));
    }

    @Test
    void createAccount_bosAd_400Donmeli() throws Exception {
        String govde = "{\"ownerName\":\"\",\"accountType\":\"STANDARD\",\"initialBalance\":100}";

        postJson("/api/accounts", govde)
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_gecersizTur_400Donmeli() throws Exception {
        String govde = "{\"ownerName\":\"Ali Veli\",\"accountType\":\"GOLD\",\"initialBalance\":100}";

        postJson("/api/accounts", govde)
                .andExpect(status().isBadRequest());
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBakiye_400Donmeli() throws Exception {
        // R-1.4: negatif initialBalance reddedilmeli (400). Rapor: hata listesine ekleyin
        String govde = "{\"ownerName\":\"Ali Veli\",\"accountType\":\"STANDARD\",\"initialBalance\":-100}";

        postJson("/api/accounts", govde)
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_bozukJson_400Donmeli() throws Exception {
        postJson("/api/accounts", "{bozuk json")
                .andExpect(status().isBadRequest());
    }

    // ---------- GET /api/accounts ----------

    @Test
    void getAllAccounts_acilanHesapListedeOlmali() throws Exception {
        String no = hesapAc("PREMIUM", 0.0);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].accountNumber", hasItem(no)));
    }

    // ---------- GET /api/accounts/{no} ----------

    @Test
    void getAccount_mevcutHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 250.0);

        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(250.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Tag("hata")
    @Test
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // R-10.2: hesap yoksa 404 donmeli
        mockMvc.perform(get("/api/accounts/0000000000"))
                .andExpect(status().isNotFound());
    }

    // ---------- POST /api/accounts/{no}/deposit ----------

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + no + "/deposit", tutarGovdesi(500.0))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(600.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Tag("hata")
    @Test
    void deposit_sifirTutar_400Donmeli() throws Exception {
        // R-2.2: amount <= 0 reddedilmeli
        String no = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + no + "/deposit", tutarGovdesi(0.0))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_negatifTutar_400Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + no + "/deposit", tutarGovdesi(-50.0))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_tutarEksik_400Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + no + "/deposit", "{}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_olmayanHesap_404Donmeli() throws Exception {
        postJson("/api/accounts/0000000000/deposit", tutarGovdesi(100.0))
                .andExpect(status().isNotFound());
    }

    @Test
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/" + no + "/freeze")).andExpect(status().isOk());

        postJson("/api/accounts/" + no + "/deposit", tutarGovdesi(100.0))
                .andExpect(status().isConflict());
    }

    @Test
    void deposit_limitAsildi_422Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 0.0);

        postJson("/api/accounts/" + no + "/deposit", tutarGovdesi(10000.01))
                .andExpect(status().isUnprocessableEntity());
    }

    // ---------- POST /api/accounts/{no}/withdraw ----------

    @Test
    void withdraw_aktifHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 1000.0);

        postJson("/api/accounts/" + no + "/withdraw", tutarGovdesi(300.0))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700.0));
    }

    @Tag("hata")
    @Test
    void withdraw_bakiyeninTamami_200Donmeli() throws Exception {
        // R-3.4: bakiyenin tamami cekilebilmeli, cekim sonrasi bakiye 0
        String no = hesapAc("STANDARD", 1000.0);

        postJson("/api/accounts/" + no + "/withdraw", tutarGovdesi(1000.0))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + no + "/withdraw", tutarGovdesi(150.0))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void withdraw_sifirTutar_400Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postJson("/api/accounts/" + no + "/withdraw", tutarGovdesi(0.0))
                .andExpect(status().isBadRequest());
    }

    @Test
    void withdraw_olmayanHesap_404Donmeli() throws Exception {
        postJson("/api/accounts/0000000000/withdraw", tutarGovdesi(100.0))
                .andExpect(status().isNotFound());
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_409Donmeli() throws Exception {
        // R-3.3: FROZEN hesaptan cekim reddedilmeli (409)
        String no = hesapAc("STANDARD", 500.0);
        mockMvc.perform(post("/api/accounts/" + no + "/freeze")).andExpect(status().isOk());

        postJson("/api/accounts/" + no + "/withdraw", tutarGovdesi(100.0))
                .andExpect(status().isConflict());
    }

    // ---------- POST /api/accounts/{no}/freeze ----------

    @Test
    void freeze_aktifHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postBos("/api/accounts/" + no + "/freeze")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"))
                .andExpect(jsonPath("$.balance").value(100.0));
    }

    @Tag("hata")
    @Test
    void freeze_zatenDondurulmusHesap_409Donmeli() throws Exception {
        // R-5.1: FROZEN hesap tekrar dondurulamaz (409)
        String no = hesapAc("STANDARD", 100.0);
        postBos("/api/accounts/" + no + "/freeze").andExpect(status().isOk());

        postBos("/api/accounts/" + no + "/freeze")
                .andExpect(status().isConflict());
    }

    @Test
    void freeze_kapaliHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 0.0);
        postBos("/api/accounts/" + no + "/close").andExpect(status().isOk());

        postBos("/api/accounts/" + no + "/freeze")
                .andExpect(status().isConflict());
    }

    @Test
    void freeze_olmayanHesap_404Donmeli() throws Exception {
        postBos("/api/accounts/0000000000/freeze")
                .andExpect(status().isNotFound());
    }

    // ---------- POST /api/accounts/{no}/unfreeze ----------

    @Test
    void unfreeze_dondurulmusHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);
        postBos("/api/accounts/" + no + "/freeze").andExpect(status().isOk());

        postBos("/api/accounts/" + no + "/unfreeze")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").value(100.0));
    }

    @Test
    void unfreeze_aktifHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        postBos("/api/accounts/" + no + "/unfreeze")
                .andExpect(status().isConflict());
    }

    @Test
    void unfreeze_olmayanHesap_404Donmeli() throws Exception {
        postBos("/api/accounts/0000000000/unfreeze")
                .andExpect(status().isNotFound());
    }

    // ---------- POST /api/accounts/{no}/close ----------

    @Test
    void close_bakiyesizHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 0.0);

        postBos("/api/accounts/" + no + "/close")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Tag("hata")
    @Test
    void close_bakiyeliHesap_409Donmeli() throws Exception {
        // R-7.2: bakiyesi 0 olmayan hesap kapatilamaz (409)
        String no = hesapAc("STANDARD", 100.0);

        postBos("/api/accounts/" + no + "/close")
                .andExpect(status().isConflict());
    }

    @Test
    void close_zatenKapaliHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 0.0);
        postBos("/api/accounts/" + no + "/close").andExpect(status().isOk());

        postBos("/api/accounts/" + no + "/close")
                .andExpect(status().isConflict());
    }

    @Test
    void close_olmayanHesap_404Donmeli() throws Exception {
        postBos("/api/accounts/0000000000/close")
                .andExpect(status().isNotFound());
    }

    // ---------- POST /api/accounts/{no}/interest ----------

    @Test
    void interest_aktifHesap_200Donmeli() throws Exception {
        // 12000 TL STANDARD: 12000 x 0.03 / 12 = 30.00 (API.md ornegi)
        String no = hesapAc("STANDARD", 12000.0);

        postBos("/api/accounts/" + no + "/interest")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(12030.0));
    }

    @Test
    void interest_dondurulmusHesap_409Donmeli() throws Exception {
        String no = hesapAc("STANDARD", 1000.0);
        postBos("/api/accounts/" + no + "/freeze").andExpect(status().isOk());

        postBos("/api/accounts/" + no + "/interest")
                .andExpect(status().isConflict());
    }

    @Test
    void interest_olmayanHesap_404Donmeli() throws Exception {
        postBos("/api/accounts/0000000000/interest")
                .andExpect(status().isNotFound());
    }

    // ---------- GET /api/accounts/{no}/transactions ----------

    @Test
    void transactions_islemlerEnYenidenEskiyeSiralanmali() throws Exception {
        String no = hesapAc("STANDARD", 1000.0);
        postJson("/api/accounts/" + no + "/deposit", tutarGovdesi(500.0)).andExpect(status().isOk());
        postJson("/api/accounts/" + no + "/withdraw", tutarGovdesi(200.0)).andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/" + no + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[0].balanceAfter").value(1300.0))
                .andExpect(jsonPath("$[1].type").value("DEPOSIT"));
    }

    @Test
    void transactions_islemsizHesap_bosListeDonmeli() throws Exception {
        String no = hesapAc("STANDARD", 100.0);

        mockMvc.perform(get("/api/accounts/" + no + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void transactions_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/0000000000/transactions"))
                .andExpect(status().isNotFound());
    }

    // ---------- Yardimci metotlar ----------

    private ResultActions postJson(String url, String govde) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private String tutarGovdesi(double tutar) {
        return "{\"amount\":" + tutar + "}";
    }


    private ResultActions postBos(String url) throws Exception {
        return mockMvc.perform(post(url));
    }

    private String hesapAc(String tur, double bakiye) throws Exception {
        String govde = "{\"ownerName\":\"Test Musteri\",\"accountType\":\"" + tur
                + "\",\"initialBalance\":" + bakiye + "}";
        String cevap = postJson("/api/accounts", govde)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cevap, "$.accountNumber");
    }
}