Feature: Aylık faiz
  Scenario Outline: Hesap türüne göre faiz eklenir
    Given müşterinin <tur> hesabında 1200 TL vardır
    When aylık faiz uygulanır
    Then müşterinin bakiyesi <son> TL olur

    Examples:
      | tur      | son  |
      | STANDARD | 1203 |
      | PREMIUM  | 1205 |

  @hata @H10
  Scenario: Faizin kuruş kısmı korunur
    Given müşterinin STANDARD hesabında 1000 TL vardır
    When aylık faiz uygulanır
    Then müşterinin bakiyesi 1002 TL 50 kuruş olur
