package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

@SpringBootTest
class AccountServiceWhiteBoxTest {
    @Autowired
    private AccountService accounts;
    @Autowired
    private TransactionService transactions;
    @Autowired
    private TransactionRepository repository;

    private String open(String type, double balance) {
        return accounts.createAccount("Test", type, balance).getAccountNumber();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void bosAdReddedilir(String name) {
        assertThrows(IllegalArgumentException.class, () -> accounts.createAccount(name, "STANDARD", 0.0));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"standard", "VIP"})
    void gecersizTurReddedilir(String type) {
        assertThrows(IllegalArgumentException.class, () -> accounts.createAccount("Test", type, 0.0));
    }

    @Test
    void varsayilanBakiyeVeArama() {
        Account a = accounts.createAccount("Test", "STANDARD", null);
        String no = a.getAccountNumber();
        assertTrue(no.matches("[0-9]{10}"));
        assertEquals(0.0, accounts.findAccount(no).orElseThrow().getBalance(), 0.001);
        assertTrue(accounts.getAllAccounts().stream().anyMatch(x -> no.equals(x.getAccountNumber())));
        assertTrue(accounts.getTransactionHistory(no).isEmpty());
        assertTrue(accounts.findAccount("yok").isEmpty());
        assertThrows(AccountNotFoundException.class, () -> accounts.getTransactionHistory("yok"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(doubles = {-1.0})
    void gecersizYatirma(Double amount) {
        String no = open("STANDARD", 100);
        assertThrows(IllegalArgumentException.class, () -> accounts.deposit(no, amount));
        assertEquals(100.0, accounts.getAccount(no).getBalance(), 0.001);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(doubles = {-1.0, 0.0})
    void gecersizCekimVeTransfer(Double amount) {
        String no = open("STANDARD", 100);
        String target = open("STANDARD", 0);
        assertThrows(IllegalArgumentException.class, () -> accounts.withdraw(no, amount));
        assertThrows(IllegalArgumentException.class, () -> accounts.transfer(no, target, amount));
        assertEquals(100.0, accounts.getAccount(no).getBalance(), 0.001);
        assertEquals(0.0, accounts.getAccount(target).getBalance(), 0.001);
    }

    private void faizKontrol(String type, double interest) {
        String no = open(type, 1200);
        assertEquals(1200 + interest, accounts.calculateInterest(no).getBalance(), 0.001);
        Transaction t = accounts.getTransactionHistory(no).get(0);
        assertEquals(TransactionType.INTEREST, t.getType());
        assertEquals(TransactionStatus.SUCCESS, t.getStatus());
        assertEquals(interest, t.getAmount(), 0.001);
    }

    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        faizKontrol("STANDARD", 3);
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        faizKontrol("PREMIUM", 5);
    }

    @Test
    void donukHesaptaFaizVeYatirmaReddedilir() {
        String no = open("STANDARD", 100);
        accounts.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accounts.calculateInterest(no));
        assertThrows(InvalidAccountStateException.class, () -> accounts.deposit(no, 5.0));
        assertEquals(100.0, accounts.getAccount(no).getBalance(), 0.001);
    }

    private void limitKontrol(String type, double first, double second) {
        String no = open(type, 30000);
        accounts.withdraw(no, first);
        accounts.withdraw(no, second);
        assertThrows(LimitExceededException.class, () -> accounts.withdraw(no, 2.0));
        assertEquals(30000 - first - second, accounts.getAccount(no).getBalance(), 0.001);
        assertEquals(first + second, transactions.getDailyWithdrawalTotal(no), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        limitKontrol("STANDARD", 2000, 3000);
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        limitKontrol("PREMIUM", 10000, 9999);
    }

    @Test
    void gecmisVeGunlukToplam() {
        String no = open("STANDARD", 100);
        accounts.deposit(no, 20.0);
        accounts.withdraw(no, 10.0);
        accounts.transfer(no, open("STANDARD", 0), 5.0);
        var history = accounts.getTransactionHistory(no);
        assertEquals(3, history.size());
        assertEquals(TransactionType.TRANSFER, history.get(0).getType());
        assertEquals(TransactionType.WITHDRAWAL, history.get(1).getType());
        assertEquals(TransactionType.DEPOSIT, history.get(2).getType());
        assertEquals(105.0, history.get(0).getBalanceAfter(), 0.001);
        assertEquals(10.0, transactions.getDailyWithdrawalTotal(no), 0.001);
    }

    @Test
    @Tag("hata")
    void negatifAcilisReddedilmeli() {
        assertThrows(IllegalArgumentException.class, () -> accounts.createAccount("Test", "STANDARD", -1.0));
    }

    @Test
    @Tag("hata")
    void donukHesaptanCekimReddedilmeli() {
        String no = open("STANDARD", 100);
        accounts.freezeAccount(no);
        assertThrows(InvalidAccountStateException.class, () -> accounts.withdraw(no, 10.0),
                () -> "Bakiye: " + accounts.getAccount(no).getBalance());
    }

    @Test
    @Tag("hata")
    void faizKurusHassasiyeti() {
        String no = open("STANDARD", 1000);
        assertEquals(1002.50, accounts.calculateInterest(no).getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void dununCekimiBuguneEklenmemeli() {
        String no = open("STANDARD", 1000);
        accounts.withdraw(no, 100.0);
        Transaction old = transactions.getHistory(no).get(0);
        old.setTimestamp(LocalDate.now().minusDays(1).atTime(12, 0));
        repository.saveAndFlush(old);
        assertTrue(transactions.getHistory(no).get(0).getTimestamp().toLocalDate().isBefore(LocalDate.now()));
        accounts.withdraw(no, 20.0);
        assertEquals(20.0, transactions.getDailyWithdrawalTotal(no), 0.001);
    }

    private void basarisizKayit(String no, TransactionType type) {
        var history = accounts.getTransactionHistory(no);
        assertEquals(1, history.size());
        assertEquals(type, history.get(0).getType());
        assertEquals(TransactionStatus.FAILED, history.get(0).getStatus());
        assertEquals(100.0, history.get(0).getBalanceAfter(), 0.001);
    }

    @Test
    @Tag("hata")
    void reddedilenYatirmaKaydi() {
        String no = open("STANDARD", 100);
        assertThrows(LimitExceededException.class, () -> accounts.deposit(no, 10001.0));
        basarisizKayit(no, TransactionType.DEPOSIT);
    }

    @Test
    @Tag("hata")
    void reddedilenCekimKaydi() {
        String no = open("STANDARD", 100);
        assertThrows(InsufficientBalanceException.class, () -> accounts.withdraw(no, 101.0));
        basarisizKayit(no, TransactionType.WITHDRAWAL);
    }
}
