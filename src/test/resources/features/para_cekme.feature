Feature: Para Çekme İşlemi
  Müşteri banka hesabından para çekmek istiyor

  Scenario: Geçerli miktarda para çekme
    Given bakiyesi 1000 TL olan aktif bir STANDARD hesap vardır
    When hesaptan 400 TL çekilir
    Then hesap bakiyesi 600 TL olmalı
    And işlem geçmişinde SUCCESS durumunda bir WITHDRAWAL kaydı bulunmalı

  @hata
  Scenario: Bakiyenin tamamı çekilebilmeli
    Given bakiyesi 1000 TL olan aktif bir STANDARD hesap vardır
    When hesaptan 1000 TL çekilir
    Then hesap bakiyesi 0 TL olmalı

  Scenario: Yetersiz bakiyede çekim reddedilmeli
    Given bakiyesi 100 TL olan aktif bir STANDARD hesap vardır
    When hesaptan 150 TL çekilmeye çalışılır
    Then çekim işlemi reddedilmeli
    And hesap bakiyesi değişmemeli

  @hata
  Scenario: Dondurulmuş hesaptan çekim reddedilmeli
    Given bakiyesi 500 TL olan dondurulmuş bir hesap vardır
    When hesaptan 100 TL çekilmeye çalışılır
    Then çekim işlemi reddedilmeli
    And hesap bakiyesi değişmemeli

  @hata
  Scenario: Reddedilen çekim FAILED olarak kaydedilmeli
    Given bakiyesi 100 TL olan aktif bir STANDARD hesap vardır
    When hesaptan 150 TL çekilmeye çalışılır
    Then çekim işlemi reddedilmeli
    And işlem geçmişinde FAILED durumunda bir WITHDRAWAL kaydı bulunmalı

  Scenario Outline: Geçersiz tutarla çekim reddedilmeli
    Given bakiyesi 1000 TL olan aktif bir STANDARD hesap vardır
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then çekim işlemi reddedilmeli
    And hesap bakiyesi değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -50   |

  Scenario Outline: Günlük çekim limitinin tamamı kullanılabilmeli
    Given bakiyesi 30000 TL olan aktif bir <tur> hesap vardır
    When hesaptan <tutar> TL çekilir
    Then hesap bakiyesi <kalan> TL olmalı

    Examples:
      | tur      | tutar | kalan |
      | STANDARD | 5000  | 25000 |

    @hata
    Examples:
      | tur     | tutar | kalan |
      | PREMIUM | 20000 | 10000 |