Feature: Para çekme
  Scenario Outline: Günlük limitin altında nakit çekme
    Given müşterinin <tur> hesabında 1000 TL vardır
    When müşteri 200 TL çeker
    Then müşterinin bakiyesi 800 TL olur

    Examples:
      | tur      |
      | STANDARD |
      | PREMIUM  |

  @hata @H02
  Scenario: Müşteri bakiyesinin tamamını çekebilir
    Given müşterinin STANDARD hesabında 100 TL vardır
    When müşteri 100 TL çeker
    Then müşterinin bakiyesi 0 TL olur
