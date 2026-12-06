Feature: Aylık Faiz Hesaplama
  Aktif hesaplara aylık faiz uygulanır; STANDARD yıllık %3, PREMIUM yıllık %5

  Scenario Outline: Aylık faiz kuruşa kadar doğru hesaplanmalı
    Given <bakiye> TL bakiyeli bir <tur> hesap vardır
    When hesaba aylık faiz uygulanır
    Then yeni bakiye <yeni> TL olmalı

    Examples:
      | tur      | bakiye   | yeni     |
      | STANDARD | 12000.00 | 12030.00 |
      | STANDARD | 0.00     | 0.00     |

    @hata
    Examples:
      | tur      | bakiye  | yeni    |
      | STANDARD | 1000.00 | 1002.50 |
      | PREMIUM  | 1000.00 | 1004.17 |
      | PREMIUM  | 2500.50 | 2510.92 |

  Scenario: Faiz uygulanınca INTEREST kaydı oluşur
    Given 12000.00 TL bakiyeli bir STANDARD hesap vardır
    When hesaba aylık faiz uygulanır
    Then faiz işlemi geçmişe SUCCESS olarak kaydedilmeli

  Scenario: Dondurulmuş hesaba faiz uygulanamaz
    Given 500.00 TL bakiyeli dondurulmuş bir hesap vardır
    When hesaba aylık faiz uygulanmaya çalışılır
    Then faiz işlemi reddedilmeli
    And hesabın bakiyesi faiz denemesinden önceki gibi kalmalı