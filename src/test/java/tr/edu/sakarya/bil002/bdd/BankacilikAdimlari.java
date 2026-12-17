package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

public class BankacilikAdimlari {
    @Autowired
    private AccountService service;
    private String no;
    private String alici;
    private RuntimeException hata;

    private void dene(Runnable islem) {
        hata = null;
        try {
            islem.run();
        } catch (IllegalArgumentException | InvalidAccountStateException | InsufficientBalanceException ex) {
            hata = ex;
        }
    }

    @Given("müşterinin {word} hesabında {int} TL vardır")
    public void hesap(String tur, int tutar) {
        no = service.createAccount("Müşteri", tur, (double) tutar).getAccountNumber();
    }

    @Given("alıcının hesabında {int} TL vardır")
    public void aliciHesabi(int tutar) {
        alici = service.createAccount("Alıcı", "STANDARD", (double) tutar).getAccountNumber();
    }

    @Given("alıcının hesabı dondurulmuştur")
    public void aliciDondur() {
        service.freezeAccount(alici);
    }

    @When("müşteri {int} TL çeker")
    public void cek(int tutar) {
        service.withdraw(no, (double) tutar);
    }

    @When("müşteri alıcıya {int} TL gönderir")
    public void gonder(int tutar) {
        service.transfer(no, alici, (double) tutar);
    }

    @When("müşteri alıcıya {int} TL göndermeyi dener")
    public void transferDene(int tutar) {
        dene(() -> gonder(tutar));
    }

    @When("müşteri hesabını dondurur")
    public void dondur() {
        service.freezeAccount(no);
    }

    @When("müşteri hesabını yeniden etkinleştirir")
    public void coz() {
        service.unfreezeAccount(no);
    }

    @When("müşteri hesabını kapatır")
    public void kapat() {
        service.closeAccount(no);
    }

    @When("müşteri hesabını kapatmayı dener")
    public void kapatmaDene() {
        dene(this::kapat);
    }

    @When("aylık faiz uygulanır")
    public void faiz() {
        service.calculateInterest(no);
    }

    @When("müşteri başlangıç tutarı belirtmeden hesap açar")
    public void tutarsizAc() {
        no = service.createAccount("Müşteri", "STANDARD", null).getAccountNumber();
    }

    @When("müşteri isim belirtmeden hesap açmayı dener")
    public void isimsizAc() {
        dene(() -> service.createAccount("", "STANDARD", 0.0));
    }

    @When("müşteri eksi {int} TL ile hesap açmayı dener")
    public void negatifAc(int tutar) {
        dene(() -> service.createAccount("Müşteri", "STANDARD", -(double) tutar));
    }

    @Then("hesap açma talebi reddedilir")
    public void acmaRet() {
        assertInstanceOf(IllegalArgumentException.class, hata);
    }

    @Then("transfer yetersiz bakiye nedeniyle reddedilir")
    public void bakiyeRet() {
        assertInstanceOf(InsufficientBalanceException.class, hata);
    }

    @Then("transfer hesap durumu nedeniyle reddedilir")
    public void durumRet() {
        assertInstanceOf(InvalidAccountStateException.class, hata);
    }

    @Then("hesap kapatma talebi reddedilir")
    public void kapatmaRet() {
        assertInstanceOf(InvalidAccountStateException.class, hata);
    }

    @Then("hesabın durumu {word} olur")
    public void durum(String beklenen) {
        assertEquals(AccountStatus.valueOf(beklenen), service.getAccount(no).getStatus());
    }

    @Then("müşterinin bakiyesi {int} TL olur")
    public void bakiye(int tl) {
        kurusluBakiye(tl, 0);
    }

    @Then("müşterinin bakiyesi {int} TL {int} kuruş olur")
    public void kurusluBakiye(int tl, int kurus) {
        assertEquals(tl + kurus / 100.0, service.getAccount(no).getBalance(), 0.001);
    }

    @Then("alıcının bakiyesi {int} TL olur")
    public void aliciBakiye(int tl) {
        assertEquals(tl, service.getAccount(alici).getBalance(), 0.001);
    }
}
