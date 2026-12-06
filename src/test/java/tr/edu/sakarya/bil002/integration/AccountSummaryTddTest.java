package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * TDD: GET /api/accounts/{no}/summary ozelligi icin testler.
 * Ozet yalnizca BASARILI yatirma ve cekme islemlerini sayar.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountSummaryTddTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void summary_yatirmaVeCekmeSonrasi_toplamlarDogruDonmeli() throws Exception {
        String hesapNo = yeniHesapAc();
        islemYap(hesapNo, "deposit", 1000.0);
        islemYap(hesapNo, "deposit", 500.0);
        islemYap(hesapNo, "withdraw", 300.0);

        mockMvc.perform(get("/api/accounts/" + hesapNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(1500.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(300.0))
                .andExpect(jsonPath("$.transactionCount").value(3));
    }

    @Test
    void summary_islemsizYeniHesap_sifirDonmeli() throws Exception {
        String hesapNo = yeniHesapAc();

        mockMvc.perform(get("/api/accounts/" + hesapNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(0));
    }

    private String yeniHesapAc() throws Exception {
        String govde = "{\"ownerName\":\"Tdd Test\",\"accountType\":\"STANDARD\",\"initialBalance\":0}";
        String cevap = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(govde))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cevap, "$.accountNumber");
    }

    private void islemYap(String hesapNo, String islem, double tutar) throws Exception {
        mockMvc.perform(post("/api/accounts/" + hesapNo + "/" + islem)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":" + tutar + "}"))
                .andExpect(status().isOk());
    }
}
