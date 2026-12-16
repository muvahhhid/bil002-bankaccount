package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    @Tag("ep")
    void deposit_gecerliMiktar_basarili() {
        // EP-01 · R-2.5
        Account hesap = accountService.createAccount("Magomed Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        accountService.deposit(no, 250.0);

        assertEquals(1250.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    @Tag("ep")
    @Tag("hata") // H-01
    void deposit_sifirMiktar_reddedilmeli() {
        // EP-02 · R-2.2, G-4
        Account hesap = accountService.createAccount("Magomed Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));

        Account sonuc = accountService.getAccount(no);
        assertEquals(1000.0, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("ep")
    void deposit_negatifMiktar_reddedilmeli() {
        // EP-03 · R-2.2, G-4
        Account hesap = accountService.createAccount("Magomed Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, -50.0));

        Account sonuc = accountService.getAccount(no);
        assertEquals(1000.0, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("ep")
    void deposit_dondurulmusHesap_reddedilmeli() {
        // EP-04 · R-2.3, G-4
        Account hesap = accountService.createAccount("Magomed Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 250.0));

        Account sonuc = accountService.getAccount(no);
        assertEquals(1000.0, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.FROZEN, sonuc.getStatus());
    }

    @Test
    @Tag("ep")
    void deposit_kapaliHesap_reddedilmeli() {
        // EP-05 · R-2.3, G-4
        Account hesap = accountService.createAccount("Magomed Test", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 250.0));

        Account sonuc = accountService.getAccount(no);
        assertEquals(0.0, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Test
    void deposit_sifirTL_sinirDegeri() {
        // TODO
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        // TODO
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        // TODO
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        // TODO
    }

    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // TODO
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // TODO
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // TODO
    }

    @Test
    void hesap_donduruldutanAktife() {
        // TODO
    }

    @Test
    void hesap_aktiftenKapali() {
        // TODO
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // TODO
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // TODO
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // TODO
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // TODO
    }

    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // TODO
    }

    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // TODO
    }
}
