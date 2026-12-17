Feature: Hesap durumunun yönetilmesi
  Scenario: Dondurulan hesap tekrar kullanılabilir
    Given müşterinin STANDARD hesabında 300 TL vardır
    When müşteri hesabını dondurur
    Then hesabın durumu FROZEN olur
    When müşteri hesabını yeniden etkinleştirir
    Then hesabın durumu ACTIVE olur
    And müşterinin bakiyesi 300 TL olur

  Scenario: Boş hesap kapatılabilir
    Given müşterinin STANDARD hesabında 0 TL vardır
    When müşteri hesabını kapatır
    Then hesabın durumu CLOSED olur

  @hata @H04
  Scenario: Bakiyesi olan hesap kapatılamaz
    Given müşterinin STANDARD hesabında 300 TL vardır
    When müşteri hesabını kapatmayı dener
    Then hesap kapatma talebi reddedilir
    And hesabın durumu ACTIVE olur
    And müşterinin bakiyesi 300 TL olur
