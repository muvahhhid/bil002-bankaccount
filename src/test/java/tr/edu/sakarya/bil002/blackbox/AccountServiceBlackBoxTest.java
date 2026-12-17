package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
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
    @Tag("bva")
    @Tag("hata") // H-01
    void deposit_sifirTL_sinirDegeri() {
        // BVA-01 · R-2.2
        String no = accountService.createAccount("Magomed Test", "STANDARD", 0.00).getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.00));

        Account sonuc = accountService.getAccount(no);
        assertEquals(0.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_birKurus_minimumGecerli() {
        // BVA-02 · R-2.2
        String no = accountService.createAccount("Magomed Test", "STANDARD", 0.00).getAccountNumber();

        accountService.deposit(no, 0.01);

        Account sonuc = accountService.getAccount(no);
        assertEquals(0.01, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_standartMaksimum_10000TL() {
        // BVA-03 · R-2.4
        String no = accountService.createAccount("Magomed Test", "STANDARD", 100.00).getAccountNumber();

        accountService.deposit(no, 10000.00);

        Account sonuc = accountService.getAccount(no);
        assertEquals(10100.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_standartLimitUstu_reddedilmeli() {
        // BVA-04 · R-2.4
        String no = accountService.createAccount("Magomed Test", "STANDARD", 100.00).getAccountNumber();

        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 10000.01));

        Account sonuc = accountService.getAccount(no);
        assertEquals(100.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    @Tag("hata") // H-02
    void withdraw_tamBakiye_cekilebilmeli() {
        // BVA-05 · R-3.4
        String no = accountService.createAccount("Magomed Test", "STANDARD", 750.00).getAccountNumber();

        accountService.withdraw(no, 750.00);

        Account sonuc = accountService.getAccount(no);
        assertEquals(0.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // BVA-06 · R-3.4
        String no = accountService.createAccount("Magomed Test", "STANDARD", 750.00).getAccountNumber();

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 750.01));

        Account sonuc = accountService.getAccount(no);
        assertEquals(750.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_standartLimitAlti_basarili() {
        // BVA-07 · R-2.4
        String no = accountService.createAccount("Magomed Test", "STANDARD", 100.00).getAccountNumber();

        accountService.deposit(no, 9999.99);

        Account sonuc = accountService.getAccount(no);
        assertEquals(10099.99, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_premiumLimitAlti_basarili() {
        // BVA-08 · R-2.4
        String no = accountService.createAccount("Magomed Test", "PREMIUM", 100.00).getAccountNumber();

        accountService.deposit(no, 49999.99);

        Account sonuc = accountService.getAccount(no);
        assertEquals(50099.99, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_premiumLimit_basarili() {
        // BVA-09 · R-2.4
        String no = accountService.createAccount("Magomed Test", "PREMIUM", 100.00).getAccountNumber();

        accountService.deposit(no, 50000.00);

        Account sonuc = accountService.getAccount(no);
        assertEquals(50100.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void deposit_premiumLimitUstu_reddedilmeli() {
        // BVA-10 · R-2.4
        String no = accountService.createAccount("Magomed Test", "PREMIUM", 100.00).getAccountNumber();

        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 50000.01));

        Account sonuc = accountService.getAccount(no);
        assertEquals(100.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void withdraw_standartGunlukLimit_basarili() {
        // BVA-11 · R-3.5
        String no = accountService.createAccount("Magomed Test", "STANDARD", 6000.00).getAccountNumber();
        accountService.withdraw(no, 1000.0);

        accountService.withdraw(no, 4000.00);

        Account sonuc = accountService.getAccount(no);
        assertEquals(1000.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void withdraw_standartGunlukLimitUstu_reddedilmeli() {
        // BVA-12 · R-3.5
        String no = accountService.createAccount("Magomed Test", "STANDARD", 6000.00).getAccountNumber();
        accountService.withdraw(no, 1000.0);

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 4000.01));

        Account sonuc = accountService.getAccount(no);
        assertEquals(5000.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    @Tag("hata") // H-03
    void withdraw_premiumGunlukLimit_basarili() {
        // BVA-13 · R-3.5
        String no = accountService.createAccount("Magomed Test", "PREMIUM", 21000.00).getAccountNumber();
        accountService.withdraw(no, 1000.0);

        accountService.withdraw(no, 19000.00);

        Account sonuc = accountService.getAccount(no);
        assertEquals(1000.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    @Test
    @Tag("bva")
    void withdraw_premiumGunlukLimitUstu_reddedilmeli() {
        // BVA-14 · R-3.5
        String no = accountService.createAccount("Magomed Test", "PREMIUM", 21000.00).getAccountNumber();
        accountService.withdraw(no, 1000.0);

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 19000.01));

        Account sonuc = accountService.getAccount(no);
        assertEquals(20000.00, sonuc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
    }

    // Durum geçişleri · Gereksinimler 4.2

    @Test
    @Tag("st")
    void hesap_aktiftenDonduruldu() {
        // ST-01
        String no = hesapAc("STANDARD", 100.0);

        accountService.freezeAccount(no);

        hesapDogrula(no, AccountStatus.FROZEN, 100.0);
    }

    @Test
    @Tag("st")
    void hesap_aktifHesapCozulemez() {
        // ST-02
        String no = hesapAc("STANDARD", 100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));

        hesapDogrula(no, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("st")
    void hesap_aktiftenKapali() {
        // ST-03
        String no = hesapAc("STANDARD", 0.0);

        accountService.closeAccount(no);

        hesapDogrula(no, AccountStatus.CLOSED, 0.0);
    }

    @Test
    @Tag("st")
    @Tag("hata") // H-04
    void hesap_bakiyeliAktifKapatilamaz() {
        // ST-04
        String no = hesapAc("STANDARD", 100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no),
                () -> "Son durum: " + durumVeBakiye(no));

        hesapDogrula(no, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("st")
    @Tag("hata") // H-05
    void hesap_tekrarDondurulamaz() {
        // ST-05
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no),
                () -> "Son durum: " + durumVeBakiye(no));

        hesapDogrula(no, AccountStatus.FROZEN, 100.0);
    }

    @Test
    @Tag("st")
    void hesap_donduruldutanAktife() {
        // ST-06
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);

        accountService.unfreezeAccount(no);

        hesapDogrula(no, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("st")
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // ST-07
        String no = hesapAc("STANDARD", 0.0);
        accountService.freezeAccount(no);

        accountService.closeAccount(no);

        hesapDogrula(no, AccountStatus.CLOSED, 0.0);
    }

    @Test
    @Tag("st")
    @Tag("hata") // H-04
    void hesap_bakiyeliDonukKapatilamaz() {
        // ST-08
        String no = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no),
                () -> "Son durum: " + durumVeBakiye(no));

        hesapDogrula(no, AccountStatus.FROZEN, 100.0);
    }

    @Test
    @Tag("st")
    void hesap_kapaliDondurulamaz() {
        // ST-09
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no),
                () -> "Son durum: " + durumVeBakiye(no));

        hesapDogrula(no, AccountStatus.CLOSED, 0.0);
    }

    @Test
    @Tag("st")
    void hesap_kapaliHesapYenidenAcilamaz() {
        // ST-10
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));

        hesapDogrula(no, AccountStatus.CLOSED, 0.0);
    }

    @Test
    @Tag("st")
    void hesap_kapaliTekrarKapatilamaz() {
        // ST-11
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no),
                () -> "Son durum: " + durumVeBakiye(no));

        hesapDogrula(no, AccountStatus.CLOSED, 0.0);
    }

    // Karar tablosu · Transfer ve yatırma limitleri

    @Test
    @Tag("dt")
    void transfer_ikisiDeAktif_basarili() {
        // DT-01
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);

        accountService.transfer(kaynak, hedef, 250.0);

        hesapDogrula(kaynak, AccountStatus.ACTIVE, 750.0);
        hesapDogrula(hedef, AccountStatus.ACTIVE, 350.0);
    }

    @Test
    @Tag("dt")
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // DT-02
        String kaynak = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(kaynak);
        String hedef = hesapAc("STANDARD", 100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 250.0),
                () -> "Son durum: " + durumVeBakiye(kaynak) + " -> " + durumVeBakiye(hedef));

        hesapDogrula(kaynak, AccountStatus.FROZEN, 1000.0);
        hesapDogrula(hedef, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("dt")
    @Tag("hata") // H-06
    void transfer_hedefDondurulmus_reddedilmeli() {
        // DT-03
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(hedef);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 250.0),
                () -> "Son durum: " + durumVeBakiye(kaynak) + " -> " + durumVeBakiye(hedef));

        hesapDogrula(kaynak, AccountStatus.ACTIVE, 1000.0);
        hesapDogrula(hedef, AccountStatus.FROZEN, 100.0);
    }

    @Test
    @Tag("dt")
    @Tag("hata") // H-07
    void transfer_ayniHesap_reddedilmeli() {
        // DT-04
        String kaynak = hesapAc("STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(kaynak, kaynak, 250.0),
                () -> "Son durum: " + durumVeBakiye(kaynak));

        hesapDogrula(kaynak, AccountStatus.ACTIVE, 1000.0);
    }

    @Test
    @Tag("dt")
    void transfer_yetersizBakiye_reddedilmeli() {
        // DT-05
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);

        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(kaynak, hedef, 1001.0),
                () -> "Son durum: " + durumVeBakiye(kaynak) + " -> " + durumVeBakiye(hedef));

        hesapDogrula(kaynak, AccountStatus.ACTIVE, 1000.0);
        hesapDogrula(hedef, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("dt")
    void transfer_tamBakiye_basarili() {
        // DT-06
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 100.0);

        accountService.transfer(kaynak, hedef, 1000.0);

        hesapDogrula(kaynak, AccountStatus.ACTIVE, 0.0);
        hesapDogrula(hedef, AccountStatus.ACTIVE, 1100.0);
    }

    @Test
    @Tag("dt")
    @Tag("hata") // H-06
    void transfer_kapaliHedef_reddedilmeli() {
        // DT-07
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(hedef);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 250.0),
                () -> "Son durum: " + durumVeBakiye(kaynak) + " -> " + durumVeBakiye(hedef));

        hesapDogrula(kaynak, AccountStatus.ACTIVE, 1000.0);
        hesapDogrula(hedef, AccountStatus.CLOSED, 0.0);
    }

    @Test
    @Tag("dt")
    void transfer_kapaliKaynak_reddedilmeli() {
        // DT-08
        String kaynak = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(kaynak);
        String hedef = hesapAc("STANDARD", 100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 250.0),
                () -> "Son durum: " + durumVeBakiye(kaynak) + " -> " + durumVeBakiye(hedef));

        hesapDogrula(kaynak, AccountStatus.CLOSED, 0.0);
        hesapDogrula(hedef, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("dt")
    void transfer_ikiDonukHesap_reddedilmeli() {
        // DT-09
        String kaynak = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(kaynak);
        String hedef = hesapAc("STANDARD", 100.0);
        accountService.freezeAccount(hedef);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kaynak, hedef, 250.0),
                () -> "Son durum: " + durumVeBakiye(kaynak) + " -> " + durumVeBakiye(hedef));

        hesapDogrula(kaynak, AccountStatus.FROZEN, 1000.0);
        hesapDogrula(hedef, AccountStatus.FROZEN, 100.0);
    }

    @Test
    @Tag("dt")
    void deposit_standardHesaba15000TL() {
        // DT-10
        String no = hesapAc("STANDARD", 100.0);

        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 15000.0));

        hesapDogrula(no, AccountStatus.ACTIVE, 100.0);
    }

    @Test
    @Tag("dt")
    void deposit_premiumHesaba15000TL() {
        // DT-11
        String no = hesapAc("PREMIUM", 100.0);

        accountService.deposit(no, 15000.0);

        hesapDogrula(no, AccountStatus.ACTIVE, 15100.0);
    }

    private String durumVeBakiye(String no) {
        Account hesap = accountService.getAccount(no);
        return hesap.getStatus() + " / " + hesap.getBalance() + " TL";
    }

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Magomed Test", tur, bakiye).getAccountNumber();
    }

    private void hesapDogrula(String no, AccountStatus durum, double bakiye) {
        Account hesap = accountService.getAccount(no);
        assertEquals(durum, hesap.getStatus());
        assertEquals(bakiye, hesap.getBalance(), 0.001);
    }
}
