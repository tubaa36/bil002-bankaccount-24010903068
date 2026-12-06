Feature: Hesaplar Arası Transfer
  Müşteri bir hesabından başka bir hesaba para aktarmak istiyor

  Scenario: Geçerli transfer iki hesabı da günceller
    Given aktif bir gönderen hesapta 1000 TL vardır
    And aktif bir alıcı hesapta 200 TL vardır
    When gönderenden alıcıya 300 TL transfer edilir
    Then gönderen hesabın bakiyesi 700 TL olmalı
    And alıcı hesabın bakiyesi 500 TL olmalı
    And her iki hesapta da SUCCESS durumunda bir TRANSFER kaydı bulunmalı

  Scenario: Bakiyenin tamamı transfer edilebilmeli
    Given aktif bir gönderen hesapta 500 TL vardır
    And aktif bir alıcı hesapta 0 TL vardır
    When gönderenden alıcıya 500 TL transfer edilir
    Then gönderen hesabın bakiyesi 0 TL olmalı
    And alıcı hesabın bakiyesi 500 TL olmalı

  Scenario: Yetersiz bakiyede transfer reddedilmeli
    Given aktif bir gönderen hesapta 100 TL vardır
    And aktif bir alıcı hesapta 50 TL vardır
    When gönderenden alıcıya 150 TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli
    And alıcı hesabın bakiyesi değişmemeli

  @hata
  Scenario: Aynı hesaba transfer reddedilmeli
    Given aktif bir gönderen hesapta 1000 TL vardır
    When gönderenden kendisine 100 TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli

  Scenario: Dondurulmuş hesaptan transfer reddedilmeli
    Given dondurulmuş bir gönderen hesapta 1000 TL vardır
    And aktif bir alıcı hesapta 0 TL vardır
    When gönderenden alıcıya 100 TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli
    And alıcı hesabın bakiyesi değişmemeli

  @hata
  Scenario: Dondurulmuş hesaba transfer reddedilmeli
    Given aktif bir gönderen hesapta 1000 TL vardır
    And dondurulmuş bir alıcı hesapta 0 TL vardır
    When gönderenden alıcıya 100 TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli
    And alıcı hesabın bakiyesi değişmemeli

  Scenario: Olmayan hesaba transfer reddedilmeli
    Given aktif bir gönderen hesapta 1000 TL vardır
    When gönderenden olmayan bir hesaba 100 TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli

  Scenario: Transfer günlük çekim limitine dahil edilmez
    Given aktif bir gönderen hesapta 20000 TL vardır
    And aktif bir alıcı hesapta 0 TL vardır
    When gönderenden alıcıya 6000 TL transfer edilir
    And gönderen hesaptan 5000 TL çekilir
    Then gönderen hesabın bakiyesi 9000 TL olmalı

  Scenario Outline: Geçersiz tutarla transfer reddedilmeli
    Given aktif bir gönderen hesapta 1000 TL vardır
    And aktif bir alıcı hesapta 0 TL vardır
    When gönderenden alıcıya <tutar> TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -25   |