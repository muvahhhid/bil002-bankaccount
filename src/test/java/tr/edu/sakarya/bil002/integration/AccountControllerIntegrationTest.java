package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {
    private static final String ACC = "/api/accounts";
    private static final String TX = "/api/transactions";
    private static final String MISSING = "0000000000";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;

    private ResultActions send(String path, Object body) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(body)));
    }

    private String open(int balance) throws Exception {
        var result = send(ACC, Map.of("ownerName", "Magomed Test", "accountType", "STANDARD",
                "initialBalance", balance)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").value((double) balance))
                .andExpect(jsonPath("$.ownerName").value("Magomed Test"));
        return mapper.readTree(result.andReturn().getResponse().getContentAsByteArray())
                .required("accountNumber").asText();
    }

    private void error(ResultActions result, int code) throws Exception {
        result.andExpect(status().is(code)).andExpect(jsonPath("$.status").value(code))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value(result.andReturn().getRequest().getRequestURI()));
    }

    private void balance(String no, double expected) throws Exception {
        mockMvc.perform(get(ACC + "/" + no)).andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(expected));
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        org.junit.jupiter.api.Assertions.assertTrue(open(100).matches("[0-9]{10}"));
    }

    @Test
    void bosAdReddedilir() throws Exception {
        error(send(ACC, Map.of("ownerName", "", "accountType", "STANDARD")), 400);
    }

    @Test
    void listeYeniHesabiIcerir() throws Exception {
        String no = open(10);
        mockMvc.perform(get(ACC)).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].accountNumber", hasItem(no)));
    }

    @Test
    void xmlListeDesteklenmez() throws Exception {
        mockMvc.perform(get(ACC).accept(MediaType.APPLICATION_XML)).andExpect(status().isNotAcceptable());
    }

    @Test
    void mevcutHesapBulunur() throws Exception {
        balance(open(123), 123);
    }

    @Test
    @Tag("hata")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        error(mockMvc.perform(get(ACC + "/" + MISSING)), 404);
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String no = open(100);
        send(ACC + "/" + no + "/deposit", Map.of("amount", 20)).andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(120.0));
        balance(no, 120);
    }

    @Test
    void yatirmaTutariZorunlu() throws Exception {
        error(send(ACC + "/" + open(100) + "/deposit", Map.of()), 400);
    }

    @Test
    void cekimBakiyeyiAzaltir() throws Exception {
        send(ACC + "/" + open(100) + "/withdraw", Map.of("amount", 20))
                .andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(80.0));
    }

    @Test
    void yetersizBakiye() throws Exception {
        String no = open(100);
        error(send(ACC + "/" + no + "/withdraw", Map.of("amount", 101)), 422);
        balance(no, 100);
    }

    private void change(String no, String action, String state) throws Exception {
        mockMvc.perform(post(ACC + "/" + no + "/" + action)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(state));
    }

    @Test
    void dondur() throws Exception {
        change(open(50), "freeze", "FROZEN");
    }

    @Test
    void kapaliHesapDondurulamaz() throws Exception {
        String no = open(0);
        change(no, "close", "CLOSED");
        error(mockMvc.perform(post(ACC + "/" + no + "/freeze")), 409);
    }

    @Test
    void etkinlestir() throws Exception {
        String no = open(50);
        change(no, "freeze", "FROZEN");
        change(no, "unfreeze", "ACTIVE");
    }

    @Test
    void aktifHesapCozulemez() throws Exception {
        error(mockMvc.perform(post(ACC + "/" + open(50) + "/unfreeze")), 409);
    }

    @Test
    void kapat() throws Exception {
        change(open(0), "close", "CLOSED");
    }

    @Test
    void ikiKezKapatilamaz() throws Exception {
        String no = open(0);
        change(no, "close", "CLOSED");
        error(mockMvc.perform(post(ACC + "/" + no + "/close")), 409);
    }

    @Test
    void faizEklenir() throws Exception {
        mockMvc.perform(post(ACC + "/" + open(1200) + "/interest"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(1203.0));
    }

    @Test
    void donukHesabaFaizUygulanmaz() throws Exception {
        String no = open(1200);
        change(no, "freeze", "FROZEN");
        error(mockMvc.perform(post(ACC + "/" + no + "/interest")), 409);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/accounts/{no}/transactions", "/api/transactions/{no}"})
    void gecmis(String path) throws Exception {
        String no = open(0);
        send(ACC + "/" + no + "/deposit", Map.of("amount", 5)).andExpect(status().isOk());
        mockMvc.perform(get(path, no)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[0].amount").value(5.0))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/accounts/{no}/transactions", "/api/transactions/{no}", "/api/accounts/{no}/summary"})
    void bilinmeyenHesap(String path) throws Exception {
        error(mockMvc.perform(get(path, MISSING)), 404);
    }

    @Test
    void transferIkiBakiyeyiGunceller() throws Exception {
        String from = open(100);
        String to = open(0);
        send(TX + "/transfer", Map.of("fromAccount", from, "toAccount", to, "amount", 40))
                .andExpect(status().isOk()).andExpect(jsonPath("$.fromAccount").value(from))
                .andExpect(jsonPath("$.toAccount").value(to)).andExpect(jsonPath("$.amount").value(40.0));
        balance(from, 60);
        balance(to, 40);
    }

    @Test
    void transferBasarisizsaBakiyelerKorunur() throws Exception {
        String from = open(100);
        String to = open(0);
        error(send(TX + "/transfer", Map.of("fromAccount", from, "toAccount", to, "amount", 101)), 422);
        balance(from, 100);
        balance(to, 0);
    }

    @Test
    void ozetTransferiYatirmaSaymaz() throws Exception {
        String no = open(100);
        send(TX + "/transfer", Map.of("fromAccount", no, "toAccount", open(0), "amount", 10))
                .andExpect(status().isOk());
        mockMvc.perform(get(ACC + "/" + no + "/summary")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(1));
    }
}
