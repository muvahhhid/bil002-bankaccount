Feature: Hesaplar arası transfer
  Background:
    Given müşterinin STANDARD hesabında 500 TL vardır
    And alıcının hesabında 100 TL vardır

  Scenario: İki hesabın bakiyesi birlikte güncellenir
    When müşteri alıcıya 200 TL gönderir
    Then müşterinin bakiyesi 300 TL olur
    And alıcının bakiyesi 300 TL olur

  Scenario: Yetersiz bakiye iki hesabı da korur
    When müşteri alıcıya 501 TL göndermeyi dener
    Then transfer yetersiz bakiye nedeniyle reddedilir
    And müşterinin bakiyesi 500 TL olur
    And alıcının bakiyesi 100 TL olur

  @hata @H06
  Scenario: Dondurulmuş hesaba transfer yapılamaz
    Given alıcının hesabı dondurulmuştur
    When müşteri alıcıya 200 TL göndermeyi dener
    Then transfer hesap durumu nedeniyle reddedilir
    And müşterinin bakiyesi 500 TL olur
    And alıcının bakiyesi 100 TL olur
