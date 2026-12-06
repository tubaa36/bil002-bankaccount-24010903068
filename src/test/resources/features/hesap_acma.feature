Feature: Hesap Açma
  Müşteri geçerli bilgilerle yeni bir banka hesabı açabilir

  Scenario Outline: Geçerli bilgilerle hesap açılır
    When "Ali Veli" adına <tur> türünde <bakiye> TL bakiyeli hesap açılır
    Then açılan hesap ACTIVE durumunda olmalı
    And açılan hesabın bakiyesi <bakiye> TL olmalı

    Examples:
      | tur      | bakiye  |
      | STANDARD | 0.00    |
      | STANDARD | 100.00  |
      | PREMIUM  | 5000.00 |

  Scenario: Başlangıç bakiyesi verilmezse bakiye sıfır olur
    When "Ali Veli" adına STANDARD türünde bakiyesiz hesap açılır
    Then açılan hesabın bakiyesi 0.00 TL olmalı

  Scenario: Hesap numarası 10 haneli ve ilk hanesi sıfır olmayan rakamlardan oluşur
    When "Ali Veli" adına STANDARD türünde 100.00 TL bakiyeli hesap açılır
    Then açılan hesabın numarası 10 haneli ve ilk hanesi sıfırdan farklı olmalı

  Scenario: Hesap açılışı için işlem kaydı oluşturulmaz
    When "Ali Veli" adına STANDARD türünde 100.00 TL bakiyeli hesap açılır
    Then açılan hesap için işlem kaydı bulunmamalı

  Scenario: Boş isimle hesap açılamaz
    When "" adına STANDARD türünde 100.00 TL bakiyeli hesap açılmaya çalışılır
    Then hesap açma işlemi reddedilmeli

  Scenario: Yalnızca boşluklardan oluşan isimle hesap açılamaz
    When "   " adına STANDARD türünde 100.00 TL bakiyeli hesap açılmaya çalışılır
    Then hesap açma işlemi reddedilmeli

  Scenario Outline: Geçersiz hesap türüyle hesap açılamaz
    When "Ali Veli" adına <tur> türünde 100.00 TL bakiyeli hesap açılmaya çalışılır
    Then hesap açma işlemi reddedilmeli

    Examples:
      | tur      |
      | GOLD     |
      | standard |

  @hata
  Scenario Outline: Negatif başlangıç bakiyesiyle hesap açılamaz
    When "Ali Veli" adına STANDARD türünde <bakiye> TL bakiyeli hesap açılmaya çalışılır
    Then hesap açma işlemi reddedilmeli

    Examples:
      | bakiye  |
      | -0.01   |
      | -100.00 |