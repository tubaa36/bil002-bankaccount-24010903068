Feature: Hesap Durumu Geçişleri
  Banka hesabı aktif, dondurulmuş veya kapalı olabilir; geçişler kurallara uymalıdır

  Scenario Outline: Geçerli durum geçişleri
    Given durumu <baslangic> ve bakiyesi <bakiye> TL olan bir hesap vardır
    When hesap için <olay> işlemi yapılır
    Then hesap durumu <beklenen> olmalı

    Examples:
      | baslangic | bakiye | olay   | beklenen |
      | ACTIVE    | 100    | DONDUR | FROZEN   |
      | FROZEN    | 100    | COZ    | ACTIVE   |
      | ACTIVE    | 0      | KAPAT  | CLOSED   |
      | FROZEN    | 0      | KAPAT  | CLOSED   |

  Scenario Outline: Reddedilen durum geçişleri
    Given durumu <baslangic> ve bakiyesi <bakiye> TL olan bir hesap vardır
    When hesap için <olay> işlemi yapılmaya çalışılır
    Then durum değiştirme işlemi reddedilmeli
    And hesap durumu <beklenen> olmalı

    Examples:
      | baslangic | bakiye | olay   | beklenen |
      | ACTIVE    | 100    | COZ    | ACTIVE   |
      | CLOSED    | 0      | DONDUR | CLOSED   |
      | CLOSED    | 0      | COZ    | CLOSED   |
      | CLOSED    | 0      | KAPAT  | CLOSED   |

    @hata
    Examples:
      | baslangic | bakiye | olay   | beklenen |
      | FROZEN    | 100    | DONDUR | FROZEN   |
      | ACTIVE    | 100    | KAPAT  | ACTIVE   |
      | FROZEN    | 100    | KAPAT  | FROZEN   |

  Scenario: Dondurma ve çözme bakiyeyi değiştirmez
    Given durumu ACTIVE ve bakiyesi 750 TL olan bir hesap vardır
    When hesap için DONDUR işlemi yapılır
    And hesap için COZ işlemi yapılır
    Then hesabın bakiyesi 750 TL olarak korunmalı