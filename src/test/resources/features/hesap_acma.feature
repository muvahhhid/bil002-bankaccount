Feature: Hesap açma
  Scenario: Başlangıç tutarı belirtilmezse hesap sıfır bakiye ile açılır
    When müşteri başlangıç tutarı belirtmeden hesap açar
    Then hesabın durumu ACTIVE olur
    And müşterinin bakiyesi 0 TL olur

  Scenario: İsimsiz hesap açılamaz
    When müşteri isim belirtmeden hesap açmayı dener
    Then hesap açma talebi reddedilir

  @hata @H08
  Scenario: Negatif başlangıç tutarı reddedilir
    When müşteri eksi 1 TL ile hesap açmayı dener
    Then hesap açma talebi reddedilir
