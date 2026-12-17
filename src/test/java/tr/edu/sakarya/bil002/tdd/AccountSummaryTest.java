package tr.edu.sakarya.bil002.tdd;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.service.AccountService;

@SpringBootTest
@AutoConfigureMockMvc
class AccountSummaryTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private AccountService accounts;

    @Test
    void hesapOzetiYalnizcaSecilenHesabinIslemleriniToplar() throws Exception {
        String no = accounts.createAccount("Test", "STANDARD", 1000.0).getAccountNumber();
        String other = accounts.createAccount("Other", "STANDARD", 0.0).getAccountNumber();
        accounts.deposit(other, 500.0);
        accounts.deposit(no, 200.0);
        accounts.deposit(no, 50.0);
        accounts.withdraw(no, 40.0);

        mvc.perform(get("/api/accounts/{no}/summary", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(250.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(40.0))
                .andExpect(jsonPath("$.transactionCount").value(3));
    }

    @Test
    void islemsizHesabinOzetiSifirdir() throws Exception {
        String no = accounts.createAccount("Test", "PREMIUM", 700.0).getAccountNumber();
        mvc.perform(get("/api/accounts/{no}/summary", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(0));
    }
}
