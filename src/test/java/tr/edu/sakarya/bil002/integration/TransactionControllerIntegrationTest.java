package tr.edu.sakarya.bil002.integration;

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
 * Transfer ve alternatif islem gecmisi endpoint'lerinin entegrasyon testleri.
 * Endpoint'ler: POST /api/transactions/transfer, GET /api/transactions/{no}
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TransactionControllerIntegrationTest {

    private static final String TRANSFER_URL = "/api/transactions/transfer";

    @Autowired
    private MockMvc mockMvc;

    // ---------- POST /api/transactions/transfer ----------

    @Test
    void transfer_gecerliIstek_200Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(200.0);

        transfer(kaynak, hedef, 250.0)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.fromAccount").value(kaynak))
                .andExpect(jsonPath("$.toAccount").value(hedef))
                .andExpect(jsonPath("$.amount").value(250.0));

        mockMvc.perform(get("/api/accounts/" + kaynak))
                .andExpect(jsonPath("$.balance").value(750.0));
        mockMvc.perform(get("/api/accounts/" + hedef))
                .andExpect(jsonPath("$.balance").value(450.0));
    }

    @Test
    void transfer_bakiyeninTamami_200Donmeli() throws Exception {
        String kaynak = hesapAc(500.0);
        String hedef = hesapAc(0.0);

        transfer(kaynak, hedef, 500.0)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/accounts/" + kaynak))
                .andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void transfer_sifirTutar_400Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);

        transfer(kaynak, hedef, 0.0)
                .andExpect(status().isBadRequest());
    }

    @Test
    void transfer_eksikAlan_400Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String govde = "{\"fromAccount\":\"" + kaynak + "\",\"amount\":50}";

        postJson(TRANSFER_URL, govde)
                .andExpect(status().isBadRequest());
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_400Donmeli() throws Exception {
        // R-4.4: ayni hesaba transfer reddedilmeli (400)
        String hesap = hesapAc(1000.0);

        transfer(hesap, hesap, 100.0)
                .andExpect(status().isBadRequest());
    }

    @Test
    void transfer_olmayanHesap_404Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);

        transfer(kaynak, "0000000000", 100.0)
                .andExpect(status().isNotFound());
    }

    @Test
    void transfer_dondurulmusKaynak_409Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);
        dondur(kaynak);

        transfer(kaynak, hedef, 100.0)
                .andExpect(status().isConflict());
    }

    @Tag("hata")
    @Test
    void transfer_dondurulmusHedef_409Donmeli() throws Exception {
        // R-4.3: hedef hesap FROZEN ise transfer reddedilmeli (409)
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);
        dondur(hedef);

        transfer(kaynak, hedef, 100.0)
                .andExpect(status().isConflict());
    }

    @Test
    void transfer_yetersizBakiye_422Donmeli() throws Exception {
        String kaynak = hesapAc(100.0);
        String hedef = hesapAc(0.0);

        transfer(kaynak, hedef, 150.0)
                .andExpect(status().isUnprocessableEntity());
    }

    // ---------- GET /api/transactions/{no} ----------

    @Test
    void history_transferSonrasiHerIkiHesaptaKayitOlmali() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);
        transfer(kaynak, hedef, 300.0).andExpect(status().isOk());

        mockMvc.perform(get("/api/transactions/" + kaynak))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("TRANSFER"))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[0].balanceAfter").value(700.0));
        mockMvc.perform(get("/api/transactions/" + hedef))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("TRANSFER"))
                .andExpect(jsonPath("$[0].balanceAfter").value(300.0));
    }

    @Test
    void history_islemsizHesap_bosListeDonmeli() throws Exception {
        String hesap = hesapAc(100.0);

        mockMvc.perform(get("/api/transactions/" + hesap))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void history_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/transactions/0000000000"))
                .andExpect(status().isNotFound());
    }

    // ---------- Yardimci metotlar ----------

    private ResultActions postJson(String url, String govde) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private ResultActions transfer(String kaynak, String hedef, double tutar) throws Exception {
        String govde = "{\"fromAccount\":\"" + kaynak + "\",\"toAccount\":\"" + hedef
                + "\",\"amount\":" + tutar + "}";
        return postJson(TRANSFER_URL, govde);
    }

    private void dondur(String hesapNo) throws Exception {
        mockMvc.perform(post("/api/accounts/" + hesapNo + "/freeze")).andExpect(status().isOk());
    }

    private String hesapAc(double bakiye) throws Exception {
        String govde = "{\"ownerName\":\"Test Musteri\",\"accountType\":\"STANDARD\",\"initialBalance\":"
                + bakiye + "}";
        String cevap = postJson("/api/accounts", govde)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cevap, "$.accountNumber");
    }
}
