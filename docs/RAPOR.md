# BIL 002 · Yazılım Doğrulama ve Sınama

## Dönem Projesi Test Raporu

**Magomed Satuev** · 22010903152  
**Çalışma tarihleri** · 15–17 Aralık 2026

| Proje | GitHub deposu |
|---|---|
| Kısım 1 · BankAccount API | <https://github.com/muvahhhid/bil002-bankaccount> |
| Kısım 2 · Selenium ve Cucumber | <https://github.com/muvahhhid/bil002-selenium-cucumber> |

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

### 1.1 Checkstyle

15 Aralık 2026 tarihinde başlangıç sürümü Java 17 ve Maven 3.10.3 ile incelendi. `mvn checkstyle:check` komutu, projenin `checkstyle.xml` dosyasındaki kuralları uyguladı. Checkstyle 10.17.0, `src/main/java` altındaki **22 Java dosyasında 0 ihlal** bildirdi. Maven derlemeyi `BUILD SUCCESS` sonucuyla tamamladı.

Denetim adlandırma, girinti, satır uzunluğu ve içe aktarma sırası gibi kuralları kapsadı. Dosya sayısı ve ihlal sonucu `target/checkstyle-result.xml` üzerinden doğrulandı. `pom.xml` içindeki `includeTestSourceDirectory` ayarı `false` olduğu için test kaynakları bu denetimin kapsamı dışındaydı.

![Checkstyle denetim sonucu](img/checkstyle.png)

### 1.2 Test şablonlarının elle incelenmesi

Başlangıç sürümünde üç sınıfta toplam 27 test metodu yalnızca `TODO` açıklaması içeriyordu. Bu metotlar doğrulama yapmadığı için başarılı bir test çalıştırması tek başına iş kurallarının uygulandığını göstermez.

| # | Araç | Dosya ve ilk TODO satırı | Bulgu | Önem | Planlanan doğrulama |
|---|------|--------------------------|-------|------|---------------------|
| 1 | Elle inceleme | `AccountServiceBlackBoxTest.java` · 26 | 20 boş test | Test kapsamı | Beklenen bakiye, hesap durumu veya istisnayı gereksinimlerle karşılaştırmak |
| 2 | Elle inceleme | `AccountServiceWhiteBoxTest.java` · 24 | 4 boş test | Test kapsamı | Koşulların farklı sonuçlarını sınamak ve dal kapsamını ölçmek |
| 3 | Elle inceleme | `AccountControllerIntegrationTest.java` · 22 | 3 boş test | Test kapsamı | HTTP durum kodunu ve JSON gövdesini doğrulamak |

Bu gözlemler başlangıçtaki test şablonlarını tanımlar. Uygulama hataları, ilgili gereksinim ve hatayı gösteren testle birlikte Bölüm 9'da raporlanmıştır.

---

## 2. Kara Kutu Test Vakaları

Beklenen sonuçlar gereksinim belgesindeki kurallardan çıkarıldı. Her vaka için test edilen girdi, beklenen davranış ve gözlenen sonuç karşılaştırıldı.

| Teknik | Çalıştırma | Hata gösteren | Bulgu |
|---|---|---|---|
| Denklik sınıfı | 5 | 1 | H-01 |
| Sınır değer analizi | 14 | 3 | H-01, H-02, H-03 |
| Karar tablosu | 11 | 3 | H-06, H-07 |
| Durum geçişi | 11 | 3 | H-04, H-05 |

10 başarısız kontrol 7 ayrı kusura işaret etti. Örneğin sıfır tutarlı yatırma hem geçersiz denklik sınıfına hem de tutar sınırına girer.

### 2.1 Denklik Sınıfı Tablosu

Her testte yeni bir `STANDARD` hesap açıldı. Tutar ve hesap durumu ayrı ayrı değiştirilerek geçerli ve geçersiz sınıflar sınandı.

| Test ID | Test metodu | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|
| EP-01 | `deposit_gecerliMiktar_basarili` | ACTIVE, 1.000 TL, yatırılan 250 TL | 1.250 TL (R-2.5) | 1.250 TL | Geçti |
| EP-02 | `deposit_sifirMiktar_reddedilmeli` | ACTIVE, 1.000 TL, yatırılan 0 TL | İşlem reddedilir (R-2.2) | Metot istisna fırlatmadan döndü | Başarısız · H-01 |
| EP-03 | `deposit_negatifMiktar_reddedilmeli` | ACTIVE, 1.000 TL, yatırılan −50 TL | Ret, bakiye ve durum korunur (R-2.2, G-4) | Ret, 1.000 TL, ACTIVE | Geçti |
| EP-04 | `deposit_dondurulmusHesap_reddedilmeli` | FROZEN, 1.000 TL, yatırılan 250 TL | Ret, bakiye ve durum korunur (R-2.3, G-4) | Ret, 1.000 TL, FROZEN | Geçti |
| EP-05 | `deposit_kapaliHesap_reddedilmeli` | CLOSED, 0 TL, yatırılan 250 TL | Ret, bakiye ve durum korunur (R-2.3, G-4) | Ret, 0 TL, CLOSED | Geçti |

### 2.2 Sınır Değer Analizi Tablosu

Tüm tutarlar TL cinsindendir. Her satır için yeni bir aktif hesap açıldı. BVA-11–14 senaryolarında aynı gün önce 1.000 TL çekildi. Tabloda ikinci çekimin tutarı gösteriliyor. Bu sayede günlük toplam ile tek işlem tutarı ayrı ayrı değerlendirildi.

| Test ID ve metot | Hesap ve açılış bakiyesi | Sınır | Test değeri | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|
| BVA-01 · `deposit_sifirTL_sinirDegeri` | STANDARD, 0,00 | Alt sınır 0 (R-2.2) | 0,00 | Ret, bakiye 0,00 | İstisna oluşmadı | Başarısız · H-01 |
| BVA-02 · `deposit_birKurus_minimumGecerli` | STANDARD, 0,00 | En az 0,01 (R-2.2) | 0,01 | Kabul, bakiye 0,01 | Kabul, bakiye 0,01 | Geçti |
| BVA-03 · `deposit_standartMaksimum_10000TL` | STANDARD, 100,00 | Tek seferde 10.000 (R-2.4) | 10.000,00 | Kabul, bakiye 10.100,00 | Kabul, bakiye 10.100,00 | Geçti |
| BVA-04 · `deposit_standartLimitUstu_reddedilmeli` | STANDARD, 100,00 | Tek seferde 10.000 (R-2.4) | 10.000,01 | Ret, bakiye 100,00 | Ret, bakiye 100,00 | Geçti |
| BVA-05 · `withdraw_tamBakiye_cekilebilmeli` | STANDARD, 750,00 | Bakiye 750 (R-3.4) | 750,00 | Kabul, bakiye 0,00 | InsufficientBalanceException | Başarısız · H-02 |
| BVA-06 · `withdraw_bakiyedenFazla_reddedilmeli` | STANDARD, 750,00 | Bakiye 750 (R-3.4) | 750,01 | Ret, bakiye 750,00 | Ret, bakiye 750,00 | Geçti |
| BVA-07 · `deposit_standartLimitAlti_basarili` | STANDARD, 100,00 | Tek seferde 10.000 (R-2.4) | 9.999,99 | Kabul, bakiye 10.099,99 | Kabul, bakiye 10.099,99 | Geçti |
| BVA-08 · `deposit_premiumLimitAlti_basarili` | PREMIUM, 100,00 | Tek seferde 50.000 (R-2.4) | 49.999,99 | Kabul, bakiye 50.099,99 | Kabul, bakiye 50.099,99 | Geçti |
| BVA-09 · `deposit_premiumLimit_basarili` | PREMIUM, 100,00 | Tek seferde 50.000 (R-2.4) | 50.000,00 | Kabul, bakiye 50.100,00 | Kabul, bakiye 50.100,00 | Geçti |
| BVA-10 · `deposit_premiumLimitUstu_reddedilmeli` | PREMIUM, 100,00 | Tek seferde 50.000 (R-2.4) | 50.000,01 | Ret, bakiye 100,00 | Ret, bakiye 100,00 | Geçti |
| BVA-11 · `withdraw_standartGunlukLimit_basarili` | STANDARD, 6.000,00 | Günlük 5.000 (R-3.5) | 4.000,00 | Kabul, bakiye 1.000,00 | Kabul, bakiye 1.000,00 | Geçti |
| BVA-12 · `withdraw_standartGunlukLimitUstu_reddedilmeli` | STANDARD, 6.000,00 | Günlük 5.000 (R-3.5) | 4.000,01 | Ret, bakiye 5.000,00 | Ret, bakiye 5.000,00 | Geçti |
| BVA-13 · `withdraw_premiumGunlukLimit_basarili` | PREMIUM, 21.000,00 | Günlük 20.000 (R-3.5) | 19.000,00 | Kabul, bakiye 1.000,00 | LimitExceededException | Başarısız · H-03 |
| BVA-14 · `withdraw_premiumGunlukLimitUstu_reddedilmeli` | PREMIUM, 21.000,00 | Günlük 20.000 (R-3.5) | 19.000,01 | Ret, bakiye 20.000,00 | Ret, bakiye 20.000,00 | Geçti |

14 sınır testinin 11’i geçti. BVA-01 ve EP-02 aynı hatayı gösterdiği için iki test tek bulguya (H-01) bağlandı. BVA-05 ve BVA-13'te beklenmeyen istisnalar oluştu. Bu iki durum Maven özetinde `Errors` sütununda yer aldı.

### 2.3 Karar Tablosu

Transferlerde (R-4.3–R-4.6) tutarlar TL cinsindendir. Kaynak bakiyesi 1.000, hedef bakiyesi 100 TL'dir. Kapalı hesaplar 0 TL ile açılıp kapatılır. DT-04'te tek hesap kullanılır. Ret durumunda bakiyelerin değişmemesi beklenir.

| ID | Kaynak → Hedef | Aynı hesap | Tutar | Bakiye yeterli | Beklenen | Gerçekleşen | Test metodu |
|---|---|---|---:|---|---|---|---|
| DT-01 | ACTIVE → ACTIVE | Hayır | 250 | Evet | Kabul (750 / 350) | Kabul (750 / 350) | `transfer_ikisiDeAktif_basarili` |
| DT-02 | FROZEN → ACTIVE | Hayır | 250 | Evet | Ret | Ret | `transfer_kaynakDondurulmus_reddedilmeli` |
| DT-03 | ACTIVE → FROZEN | Hayır | 250 | Evet | Ret | Kabul (750 / 350), H-06 | `transfer_hedefDondurulmus_reddedilmeli` |
| DT-04 | ACTIVE → ACTIVE | Evet | 250 | Evet | Ret | Kabul (1.000), H-07 | `transfer_ayniHesap_reddedilmeli` |
| DT-05 | ACTIVE → ACTIVE | Hayır | 1001 | Hayır | Ret | Ret | `transfer_yetersizBakiye_reddedilmeli` |
| DT-06 | ACTIVE → ACTIVE | Hayır | 1000 | Evet | Kabul (0 / 1.100) | Kabul (0 / 1.100) | `transfer_tamBakiye_basarili` |
| DT-07 | ACTIVE → CLOSED | Hayır | 250 | Evet | Ret | Kabul (750 / 250), H-06 | `transfer_kapaliHedef_reddedilmeli` |
| DT-08 | CLOSED → ACTIVE | Hayır | 250 | Hayır | Ret | Ret | `transfer_kapaliKaynak_reddedilmeli` |
| DT-09 | FROZEN → FROZEN | Hayır | 250 | Evet | Ret | Ret | `transfer_ikiDonukHesap_reddedilmeli` |

Aynı tutarı iki farklı hesap türünde deneyerek para yatırma limitini karşılaştırdım. Başlangıç bakiyesi 100 TL'dir. Limit sınırlarındaki diğer tutarlar Bölüm 2.2'de yer alır.

| ID | Tür | Tutar (TL) | Beklenen | Gerçekleşen | Test metodu |
|---|---|---:|---|---|---|
| DT-10 | STANDARD | 15.000 | Ret, 100 TL | Ret, 100 TL | `deposit_standardHesaba15000TL` |
| DT-11 | PREMIUM | 15.000 | Kabul, 15.100 TL | Kabul, 15.100 TL | `deposit_premiumHesaba15000TL` |

### 2.4 Durum Geçiş Tablosu

GEREKSINIMLER.md belgesinin 4.2 bölümündeki 11 geçişi ayrı hesaplarla sınadım. Ret durumunda servis hata vermeli, hesap durumu ve bakiye korunmalıdır.

| ID | İlk durum | TL | İşlem | Beklenen | Gerçekleşen | Test metodu |
|---|---|---:|---|---|---|---|
| ST-01 | ACTIVE | 100 | freezeAccount | FROZEN | FROZEN | `hesap_aktiftenDonduruldu` |
| ST-02 | ACTIVE | 100 | unfreezeAccount | Ret, ACTIVE | Ret, ACTIVE | `hesap_aktifHesapCozulemez` |
| ST-03 | ACTIVE | 0 | closeAccount | CLOSED | CLOSED | `hesap_aktiftenKapali` |
| ST-04 | ACTIVE | 100 | closeAccount | Ret, ACTIVE | CLOSED, H-04 | `hesap_bakiyeliAktifKapatilamaz` |
| ST-05 | FROZEN | 100 | freezeAccount | Ret, FROZEN | Kabul, FROZEN, H-05 | `hesap_tekrarDondurulamaz` |
| ST-06 | FROZEN | 100 | unfreezeAccount | ACTIVE | ACTIVE | `hesap_donduruldutanAktife` |
| ST-07 | FROZEN | 0 | closeAccount | CLOSED | CLOSED | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` |
| ST-08 | FROZEN | 100 | closeAccount | Ret, FROZEN | CLOSED, H-04 | `hesap_bakiyeliDonukKapatilamaz` |
| ST-09 | CLOSED | 0 | freezeAccount | Ret, CLOSED | Ret, CLOSED | `hesap_kapaliDondurulamaz` |
| ST-10 | CLOSED | 0 | unfreezeAccount | Ret, CLOSED | Ret, CLOSED | `hesap_kapaliHesapYenidenAcilamaz` |
| ST-11 | CLOSED | 0 | closeAccount | Ret, CLOSED | Ret, CLOSED | `hesap_kapaliTekrarKapatilamaz` |

---

## 3. Beyaz Kutu Test Sonuçları

TDD özelliği eklenmeden önceki ab134b2 sürümünde yapılan JaCoCo ölçümünde AccountServiceBlackBoxTest ve AccountServiceWhiteBoxTest birlikte çalıştırıldı. `hata` etiketli testler ölçüm dışında tutuldu. 31 kara kutu ve 18 beyaz kutu testi geçti.

| service paketi | Dal | Satır | JVM komutu |
|---|---:|---:|---:|
| AccountService | 48/48 | 107/107 | 556/556 |
| TransactionService | Dal yok | 14/14 | 66/66 |
| Toplam | 48/48 (%100) | 121/121 (%100) | 622/622 (%100) |

%80 dal kapsama hedefi aşıldı. Kapsanmayan dal yoktur. JaCoCo doğrudan ifade (statement) sayısı vermediği için satır ve komut ölçümleri ayrı gösterildi.

| Metot | Koşul veya davranış | Örnek test metotları | Kapsandı mı? |
|---|---|---|---|
| createAccount | Ad, tür, varsayılan bakiye | bosAdReddedilir, gecersizTurReddedilir, varsayilanBakiyeVeArama | Evet |
| deposit, requireActive | Tutar ve hesap durumu | gecersizYatirma, donukHesaptaFaizVeYatirmaReddedilir | Evet |
| checkDepositLimit | Tür ve tek işlem limiti | deposit_standardHesaba15000TL, deposit_premiumHesaba15000TL | Evet |
| withdraw, transfer | null, negatif ve sıfır | gecersizCekimVeTransfer | Evet |
| ensureSufficientBalance | Yetersiz bakiye | BVA testleri, withdraw_gunlukLimitKontrol_standart | Evet |
| checkDailyWithdrawalLimit | İki tür için toplamın limiti aşması | withdraw_gunlukLimitKontrol_standart, withdraw_gunlukLimitKontrol_premium | Evet |
| calculateInterest | %3 ve %5 | calculateInterest_standartHesap_dogruFaiz, calculateInterest_premiumHesap_dogruFaiz | Evet |
| validateTransferParties, transfer | Kaynak durumu ve bakiye | transfer_kaynakDondurulmus_reddedilmeli, transfer_yetersizBakiye_reddedilmeli | Evet |
| freezeAccount, unfreezeAccount, closeAccount | Geçerli ve geçersiz durumlar | hesap_aktiftenDonduruldu, hesap_aktifHesapCozulemez, hesap_kapaliTekrarKapatilamaz | Evet |
| TransactionService | Kayıt, geçmiş sırası, çekim toplamı | gecmisVeGunlukToplam | Evet |

Tam dal kapsamı eksik kontrolleri göstermez. Örneğin çekim sırasında hesap durumunu denetleyen bir dal bulunmadığından H-09 ancak dondurulmuş hesapla yapılan ayrı denemede ortaya çıktı.

[JaCoCo CSV](kapsama/jacoco.csv)

![JaCoCo service paketi](img/jacoco.png)

---

## 4. TDD Uygulaması

**Hesap özeti** — `GET /api/accounts/{no}/summary` bir hesabın başarılı para yatırma ve çekme tutarlarını ayrı ayrı toplar. İşlem sayısı, hesap geçmişindeki tüm kayıtların sayısıdır. Açılış bakiyesi yatırma işlemi sayılmaz.

### 4.1 Kırmızı — [ac5cf57](https://github.com/muvahhhid/bil002-bankaccount/commit/ac5cf57)

`AccountSummaryTest` içinde MockMvc ile iki istek gönderildi. İlk hesapta 200 ve 50 TL yatırma, 40 TL çekme yapıldı. Başka hesaba yatırılan 500 TL hesaba katılmamalıdır. Beklenen sonuç 250 TL yatırma, 40 TL çekme ve 3 işlemdir. İkinci hesap 700 TL ile açıldı, işlem görmediği için üç değer de sıfır olmalıdır.

Uç nokta henüz tanımlanmadığı için iki istek de HTTP 404 döndürdü.

```text
AccountSummaryTest.hesapOzetiYalnizcaSecilenHesabinIslemleriniToplar:33 Status expected:<200> but was:<404>
AccountSummaryTest.islemsizHesabinOzetiSifirdir:43 Status expected:<200> but was:<404>
Tests run: 2, Failures: 2, Errors: 0, Skipped: 0
BUILD FAILURE
```

### 4.2 Yeşil — [9e51892](https://github.com/muvahhhid/bil002-bankaccount/commit/9e51892)

`AccountController` içinde hesap geçmişi okunarak tutarlar BigDecimal ile toplandı. `AccountSummary` yanıtında `totalDeposited`, `totalWithdrawn` ve `transactionCount` alanları döndürüldü. İki test de değişiklik yapılmadan geçti.

### 4.3 Yeniden düzenleme — [22ebcfd](https://github.com/muvahhhid/bil002-bankaccount/commit/22ebcfd)

Hesabın varlığını AccountService kontrol eder. TransactionService işlem geçmişini okuyup özeti hesaplar. AccountController isteği ilgili servise iletir. Aynı iki test yeniden geçti. Bu aşamada `hata` etiketi dışarıda bırakıldığında toplam 56 test geçti, Checkstyle ihlali görülmedi.

---

## 5. BDD Senaryoları

Senaryolar `src/test/resources/features/` altında, adımlar `BankacilikAdimlari.java` içindedir. Her senaryo kendi hesaplarını oluşturur. Para çekme ve faiz için aynı adımlar iki hesap türüyle çalıştırıldı. Transfer senaryolarında her iki hesabın bakiyesi de kontrol edildi.

| Dosya | Çalışan örnek | Geçen | @hata | Kontrol edilen davranış |
|---|---:|---:|---|---|
| para_cekme.feature | 3 | 2 | H-02 | İki hesap türünde çekim ve bakiyenin tamamını çekme |
| transfer.feature | 3 | 2 | H-06 | Başarılı transfer, yetersiz bakiye, dondurulmuş alıcı |
| hesap_durumu.feature | 3 | 2 | H-04 | Dondurma ve çözme, sıfır ve pozitif bakiyeyle kapatma |
| faiz.feature | 3 | 2 | H-10 | İki faiz oranı ve kuruş hassasiyeti |
| hesap_acma.feature | 3 | 2 | H-08 | Varsayılan bakiye, boş ad, negatif tutar |
| **Toplam** | **15** | **10** | **5** | |

Her Examples satırı ayrı çalıştırma sayıldı. Şablondaki iki örnek bu tabloya dahil edilmedi. Beş `@hata` senaryosu Bölüm 9'daki mevcut bulguları yeniden üretti. Örneğin 1.000 TL için beklenen 1.002,50 TL yerine 1.002 TL görüldü (H-10).

---

## 6. Entegrasyon ve API Testleri
### İlk yerel istekler

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | POST | `/api/accounts` | 201 | 201 | Başarılı |
| API-02 | GET | `/api/accounts` | 200 | 200 | Başarılı |

### Yerel API kontrolü

Yerel Spring Boot uygulamasında `Magomed Test` adına 1.000 TL başlangıç bakiyesiyle bir `STANDARD` hesap açıldı. Hesap açma yanıtında ve ardından alınan hesap listesinde aynı hesap numarası (`3776730680`), aynı bakiye ve `ACTIVE` durumu görüldü. Bu örnekte başlangıç bakiyesi ve hesap durumu R-1.4 ve R-1.6 ile uyumluydu.

Tablodaki HTTP kodları, aynı girdilerle yapılan ayrı bir yerel çalıştırmada doğrulandı. Hesap numarası her çalıştırmada sistem tarafından üretilir.

### MockMvc ile entegrasyon testleri

Spring Boot test ortamında MockMvc ile istekler denetleyiciden H2 veritabanına kadar işlendi. 12 temel uç nokta ile TDD kapsamında eklenen özet için toplam 26 test çalıştırıldı. Her satırda bir başarılı istek ve bir olumsuz durum vardır. 25 test geçti, R-10.2 ihlali H-14 olarak kaydedildi.

| İstek | Başarı kodu | Olumsuz durum | Beklenen / alınan |
|---|---:|---|---|
| POST /api/accounts | 201 | Boş ad | 400 / 400 |
| GET /api/accounts | 200 | XML yanıt talebi | 406 / 406 |
| GET /api/accounts/{no} | 200 | Olmayan hesap | 404 / **200** |
| POST /api/accounts/{no}/deposit | 200 | Eksik tutar | 400 / 400 |
| POST /api/accounts/{no}/withdraw | 200 | Yetersiz bakiye | 422 / 422 |
| POST /api/accounts/{no}/freeze | 200 | Kapalı hesap | 409 / 409 |
| POST /api/accounts/{no}/unfreeze | 200 | Aktif hesap | 409 / 409 |
| POST /api/accounts/{no}/close | 200 | İkinci kapatma | 409 / 409 |
| POST /api/accounts/{no}/interest | 200 | Donuk hesap | 409 / 409 |
| GET /api/accounts/{no}/transactions | 200 | Olmayan hesap | 404 / 404 |
| POST /api/transactions/transfer | 200 | Yetersiz bakiye | 422 / 422 |
| GET /api/transactions/{no} | 200 | Olmayan hesap | 404 / 404 |
| GET /api/accounts/{no}/summary | 200 | Olmayan hesap | 404 / 404 |

Listeleme işleminde zorunlu girdi bulunmadığı için olumsuz senaryoda yalnızca XML kabul eden bir istemci kullanıldı. Başarısız transferden sonra iki hesabın bakiyesi de yeniden sorgulandı. Özet testinde transferin işlem sayısına dahil olduğu, yatırma ve çekme tutarlarını değiştirmediği doğrulandı.

### Postman koleksiyonu

[27 istek içeren koleksiyon](postman/bankaccount.postman_collection.json) temel API için hazırlandı. Her çalıştırmada yeni hesaplar açılır. Numaralar `hesapNo`, `aliciNo` ve `bosNo` ortam değişkenlerinde tutulur. Kişisel sunucu adresi yalnızca yerel `baseUrl` değişkenine girilir. Özet uç noktası yerel projeye özgü olduğu için MockMvc ile sınandı.

Yerel HTTP ön kontrolünde koleksiyondaki istekler ve doğrulama betikleri Node.js ile çalıştırıldı. 26 kontrol geçti. 27. istekte 404 yerine 200 alındı. Bu sonuçlar yerel uygulamaya aittir.

### Canlı servis — Postman Runner

17 Aralık 2026 tarihinde `BIL002-Canli` ortamında koleksiyon bir kez çalıştırıldı. 27 isteğin tamamı gönderildi. 26 doğrulama geçti, biri başarısız oldu. Çalıştırma hatası ve atlanan test yoktu. Toplam süre 8,240 saniye, ortalama yanıt süresi 233 ms idi.

25 ve 26 numaralı istekler kapalı hesabı tekrar kapatmayı ve dondurmayı denedi. İki istekte de beklenen HTTP 409 döndüğü için testler geçti. 27 numaralı istekte bulunmayan hesap için HTTP 404 beklenirken HTTP 200 döndü. Böylece yerel testteki H-14 canlı serviste de doğrulandı.

![Postman Runner — canlı servis sonuçları](img/postman-canli.png)

---

## 7. Performans Testi Sonuçları
### Eşzamanlı para yatırma

[Test planı](../performans/bankaccount-yuk-testi.jmx) 0 TL ile yeni bir STANDARD hesap açar. 10 sanal kullanıcı, aynı hesaba altışar kez 1 TL yatırır. Her kullanıcı her yatırmadan önce bir saniye bekler. Son sorguda bakiye, doğrulanan başarılı yatırma sayısı ile karşılaştırılır. Ana ölçüm yalnızca ParaYatir satırlarını kapsar. Tüm çalıştırma ayrıca gösterilmiştir.

**Yerel ön deneme (JMeter 5.6.3)** — 60 yatırma isteğinin tamamı 200 döndürdü. Son sorguda beklenen 60 TL yerine 56 TL görüldü. Bu fark, eşzamanlı güncellemeler sırasında bazı yatırmaların bakiyeye yansımamış olabileceğini gösterir. Bu ölçüm yerel kopyaya aittir.

### Canlı servis ölçümü — 17 Aralık 2026

[Canlı servis CSV](../performans/sonuclar/sonuc.csv) · [Yerel ön deneme CSV](../performans/sonuclar/yerel-on-deneme.csv)

| Kapsam | İstek | Ortalama (ms) | 90. yüzdelik (ms) | İstek/sn | Hata oranı |
|---|---:|---:|---:|---:|---:|
| Para yatırma | 60 | 524,37 | 322 | 2,22 | %1,67 |
| Hesap açma ve son sorgu dahil | 62 | 525,29 | 335 | 2,12 | %1,61 |

![Para yatırma sürelerinin dağılımı](img/jmeter-canli.png)

**Yanıt süreleri.** 60 para yatırma denemesinin 54'ü en fazla 322 ms sürdü. Medyan 163 ms idi. 59 başarılı isteğin ortalaması 191,78 ms iken tek bir istek 20.147 ms sonunda HTTP yanıtı alınamadan zaman aşımına uğradı (`java.net.SocketTimeoutException`). Bu uzun bekleme genel ortalamayı yükseltti. Tek ölçümle gecikmenin ağdan mı yoksa sunucudan mı kaynaklandığı belirlenemez.

**Bakiye kontrolü.** Başlangıç bakiyesi 0 TL idi. Başarılı 59 yatırma için beklenen bakiye 59 × 1 TL = 59 TL olarak hesaplandı. Son sorgu HTTP 200 ile 59 TL döndürdü. Doğrulanan işlemler ile bakiye arasında fark yoktur. Zaman aşımına uğrayan isteğin sunucuda nasıl sonuçlandığı yalnızca istemci kaydından belirlenemez. Yerel H-15 bu canlı çalıştırmada tekrarlanmadı.

**Hesaplama yöntemi.** Süreler CSV'deki elapsed alanından alındı. Zaman aşımı dahil süreler küçükten büyüğe sıralandı ve 90. yüzdelik için 60 ölçümde 54., 62 ölçümde 56. değer seçildi. İstek sayısı ilk başlangıç ile son bitiş arasındaki süreye bölündü (27,000 ve 29,234 saniye). Kullanıcıların bekleme süreleri de bu aralığa dahildir. Ölçülen hız sunucunun azami kapasitesini göstermez.

---

## 8. CI/CD Pipeline

Son yerel API çalıştırmasında Checkstyle ihlali görülmedi. Hata etiketli testler ayrıldığında 88 test geçti. Bunların 31’i kara kutu, 18’i beyaz kutu, 25’i entegrasyon, 2’si TDD ve 12’si Cucumber testidir.
GitHub Actions üzerinde BIL002 CI Pipeline #12, [08cfe6c](https://github.com/muvahhhid/bil002-bankaccount/commit/08cfe6c) commit'i için 46 saniyede başarıyla tamamlandı. Checkstyle, JaCoCo ve Surefire raporları üç ayrı dosya grubu olarak üretildi.

Ana test adımı `-DexcludedGroups=hata` ile çalışır. Kusur gösteren testler `-Dgroups=hata` ile ayrı çalıştırılır. Bu adımda `continue-on-error: true` ayarlandığı için testlerin beklenen şekilde başarısız olması iş akışını durdurmaz. Özet bölümünde 22 testin 22'si kırmızı, 0'ı yeşildir. Bu sayı farklı hata sayısını göstermez. Örneğin aynı hata hem JUnit hem Cucumber ile doğrulanabilir.

![BIL002 CI Pipeline #12 — başarılı çalıştırma ve hata özeti](img/actions-12.webp)

---

## 9. Bulunan Hatalar

15 farklı bulgu kaydedildi. H-14 hem yerel API hem canlı serviste doğrulandı. H-15 yalnızca yerel eşzamanlılık denemesinde görüldü.

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| H-01 | Aktif hesaba 0 TL yatırma girişimi kabul edildi. | EP-02 ve BVA-01 | Orta |
| H-02 | Tam bakiye çekimi reddedildi. | BVA-05 | Orta |
| H-03 | PREMIUM hesapta günlük limite tam ulaşan çekim reddedildi. | BVA-13 | Orta |
| H-04 | Bakiyeli hesap kapatılabiliyor. | ST-04 ve ST-08 | Yüksek |
| H-05 | Dondurulmuş hesap tekrar dondurulabiliyor. | ST-05 | Yüksek |
| H-06 | Aktif olmayan hedef hesaba transfer yapılabiliyor. | DT-03 ve DT-07 | Kritik |
| H-07 | Aynı hesaba transfer kabul ediliyor. | DT-04 | Yüksek |
| H-08 | Negatif açılış bakiyesi kabul ediliyor. | Beyaz kutu | Yüksek |
| H-09 | Dondurulmuş hesaptan para çekilebiliyor. | Beyaz kutu | Kritik |
| H-10 | Aylık faizin kuruş kısmı kayboluyor. | Beyaz kutu | Kritik |
| H-11 | Önceki günün çekimleri bugüne ekleniyor. | Beyaz kutu | Yüksek |
| H-12 | Reddedilen yatırma geçmişte görünmüyor. | Beyaz kutu | Düşük |
| H-13 | Reddedilen çekim geçmişte görünmüyor. | Beyaz kutu | Düşük |
| H-14 | Olmayan hesap sorgusu 200 dönüyor. | API entegrasyonu | Orta |
| H-15 | Eşzamanlı yatırmaların bir kısmı bakiyeye yansımadı. | Yerel JMeter | Kritik |

### H-01 · Sıfır tutarlı para yatırma

- **Gereksinim** — R-2.2 uyarınca yatırılan tutar sıfırdan büyük olmalıdır.
- **Tekrar üretme** — 1.000 TL bakiyeli yeni bir `STANDARD` hesap açılır. Hesap `ACTIVE` durumundayken bu hesabın numarasıyla `deposit(no, 0.0)` çağrılır.
- **Beklenen** — Servis isteği bir istisna ile reddeder. Bakiye ve hesap durumu korunur.
- **Gerçekleşen** — Çağrı istisna fırlatmadan tamamlandı. Test ilk doğrulamada durduğu için sonraki bakiye ve durum kontrolleri bu senaryoda çalışmadı.
- **Test** — `AccountServiceBlackBoxTest.deposit_sifirMiktar_reddedilmeli` (`@Tag("hata")`).
- **Etki** — Geçerli tutarın alt sınırında doğrulama hatası görüldü. Bu nedenle etki düzeyi orta olarak değerlendirildi.

### H-02 · Bakiyenin tamamı çekilemiyor

- **Gereksinim** — R-3.4 ve R-3.6, bakiye kadar çekime izin verir.
- **Tekrar üretme** — 750 TL ile yeni bir aktif STANDARD hesap açılır. İlk işlem olarak 750 TL çekilir. Tutar 5.000 TL günlük limitin altındadır.
- **Beklenen** — Çekim başarılı olur ve bakiye 0 TL olur.
- **Gerçekleşen** — Servis `InsufficientBalanceException` fırlattı.
- **Yakalayan test** — `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli` (BVA-05, `@Tag("hata")`).
- **Etki** — Orta. Bakiye ile çekim tutarının eşit olduğu sınırda geçerli işlem engelleniyor.

### H-03 · PREMIUM hesapta günlük limitin tamamı kullanılamıyor

- **Gereksinim** — Bölüm 3 ve R-3.5 uyarınca günlük toplam 20.000 TL olabilir.
- **Tekrar üretme** — 21.000 TL ile bir PREMIUM hesap açılır. Aynı gün önce 1.000 TL, ardından 19.000 TL çekilir. İkinci çekim öncesi bakiye 20.000 TL olduğundan H-02'deki eşitlik koşulu oluşmaz.
- **Beklenen** — Günlük toplam 20.000 TL ve kalan bakiye 1.000 TL olur.
- **Gerçekleşen** — Servis ikinci çekimi `LimitExceededException` ile reddetti.
- **Yakalayan test** — `AccountServiceBlackBoxTest.withdraw_premiumGunlukLimit_basarili` (BVA-13, `@Tag("hata")`).
- **Etki** — Orta. Hesap sahibinin günlük üst sınıra ulaşmasını engelliyor.

### H-04 · Bakiyeli hesap kapatılabiliyor

- **Gereksinim** — R-7.2
- **Tekrar üretme** — 100 TL ile iki hesap açılır. Biri dondurulur. Her iki hesap için kapatma istenir.
- **Beklenen** — İki istek de reddedilir. Durumlar ACTIVE ve FROZEN olarak kalır.
- **Gerçekleşen** — İki hesap da CLOSED oldu. Her birinde 100 TL kaldı.
- **Yakalayan test** — `AccountServiceBlackBoxTest.hesap_bakiyeliAktifKapatilamaz`, `AccountServiceBlackBoxTest.hesap_bakiyeliDonukKapatilamaz` (`@Tag("hata")`).
- **Teknik** — Durum geçişi
- **Etki** — Yüksek

### H-05 · Dondurulmuş hesap tekrar dondurulabiliyor

- **Gereksinim** — R-5.1
- **Tekrar üretme** — 100 TL ile hesap açılır ve iki kez freezeAccount çağrılır.
- **Beklenen** — İkinci çağrı reddedilir.
- **Gerçekleşen** — İkinci çağrı hata vermedi. Hesap FROZEN durumunda ve bakiye 100 TL kaldı.
- **Yakalayan test** — `AccountServiceBlackBoxTest.hesap_tekrarDondurulamaz` (`@Tag("hata")`).
- **Teknik** — Durum geçişi
- **Etki** — Yüksek

### H-06 · Aktif olmayan hedef hesaba transfer yapılabiliyor

- **Gereksinim** — R-4.3
- **Tekrar üretme** — Her denemede 1.000 TL bakiyeli aktif kaynaktan 250 TL gönderilir. İlk hedef 100 TL bakiyeli FROZEN, ikinci hedef 0 TL bakiyeli CLOSED hesaptır.
- **Beklenen** — Transfer reddedilir. Kaynak 1.000 TL, hedefler sırasıyla 100 ve 0 TL kalır.
- **Gerçekleşen** — Her iki denemede de kaynak 750 TL oldu. Dondurulmuş hesap 350 TL, kapalı hesap 250 TL gösterdi.
- **Yakalayan test** — `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli`, `AccountServiceBlackBoxTest.transfer_kapaliHedef_reddedilmeli` (`@Tag("hata")`).
- **Teknik** — Karar tablosu
- **Etki** — Kritik

### H-07 · Aynı hesaba transfer kabul ediliyor

- **Gereksinim** — R-4.4
- **Tekrar üretme** — 1.000 TL bakiyeli aktif hesap hem kaynak hem hedef seçilerek 250 TL gönderilir.
- **Beklenen** — İşlem reddedilir.
- **Gerçekleşen** — İşlem hata vermeden tamamlandı. Bakiye 1.000 TL kaldı.
- **Yakalayan test** — `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli` (`@Tag("hata")`).
- **Teknik** — Karar tablosu
- **Etki** — Yüksek

### H-08 · Negatif açılış bakiyesi kabul ediliyor

- **Gereksinim** — R-1.4
- **Tekrar üretme** — STANDARD hesap için −1 TL başlangıç bakiyesi girilir.
- **Beklenen** — Talep reddedilir.
- **Gerçekleşen** — Servis hata vermeden hesabı açtı.
- **Yakalayan test** — `AccountServiceWhiteBoxTest.negatifAcilisReddedilmeli` (beyaz kutu, `@Tag("hata")`).
- **Etki** — Yüksek

### H-09 · Dondurulmuş hesaptan para çekilebiliyor

- **Gereksinim** — R-3.3, G-4
- **Tekrar üretme** — 100 TL bakiyeli STANDARD hesap dondurulur ve 10 TL çekilir.
- **Beklenen** — Çekim reddedilir ve bakiye 100 TL kalır.
- **Gerçekleşen** — Çekim gerçekleşti ve bakiye 90 TL oldu.
- **Yakalayan test** — `AccountServiceWhiteBoxTest.donukHesaptanCekimReddedilmeli` (beyaz kutu, `@Tag("hata")`).
- **Etki** — Kritik

### H-10 · Aylık faizin kuruş kısmı kayboluyor

- **Gereksinim** — R-8.3, R-8.4
- **Tekrar üretme** — 1.000 TL bakiyeli STANDARD hesaba aylık faiz uygulanır.
- **Beklenen** — 1.000 × 0,03 / 12 = 2,50 TL faiz ile bakiye 1.002,50 TL olur.
- **Gerçekleşen** — Tam sayı bölmesi nedeniyle bakiye 1.002 TL oldu.
- **Yakalayan test** — `AccountServiceWhiteBoxTest.faizKurusHassasiyeti` (beyaz kutu, `@Tag("hata")`).
- **Etki** — Kritik

### H-11 · Önceki günün çekimleri bugüne ekleniyor

- **Gereksinim** — G-6, Bölüm 3, R-3.5
- **Tekrar üretme** — 1.000 TL bakiyeli hesaptan 100 TL çekilir. Test veritabanında bu kaydın zamanı dün 12.00 olarak ayarlanır. Bugün 20 TL çekilip günlük toplam sorgulanır.
- **Beklenen** — Yalnızca 20 TL sayılır.
- **Gerçekleşen** — Tarih filtresi olmadığı için toplam 120 TL oldu.
- **Yakalayan test** — `AccountServiceWhiteBoxTest.dununCekimiBuguneEklenmemeli` (beyaz kutu, `@Tag("hata")`).
- **Etki** — Yüksek

### H-12 · Reddedilen yatırma geçmişte görünmüyor

- **Gereksinim** — R-2.7, Bölüm 6
- **Tekrar üretme** — 100 TL bakiyeli STANDARD hesaba 10.001 TL yatırma isteği reddedilince geçmiş sorgulanır.
- **Beklenen** — Bir DEPOSIT / FAILED kaydı ve 100 TL bakiye görünür.
- **Gerçekleşen** — Geçmiş boş döndü.
- **Yakalayan test** — `AccountServiceWhiteBoxTest.reddedilenYatirmaKaydi` (beyaz kutu, `@Tag("hata")`).
- **Etki** — Düşük

### H-13 · Reddedilen çekim geçmişte görünmüyor

- **Gereksinim** — R-3.8, Bölüm 6
- **Tekrar üretme** — 100 TL bakiyeli STANDARD hesaptan 101 TL çekme isteği reddedilince geçmiş sorgulanır.
- **Beklenen** — Bir WITHDRAWAL / FAILED kaydı ve 100 TL bakiye görünür.
- **Gerçekleşen** — Geçmiş boş döndü.
- **Yakalayan test** — `AccountServiceWhiteBoxTest.reddedilenCekimKaydi` (beyaz kutu, `@Tag("hata")`).
- **Etki** — Düşük

### H-14 · Olmayan hesap için başarılı HTTP yanıtı

- **Gereksinim** — R-10.2 ve Bölüm 7.
- **Tekrar üretme** — GET /api/accounts/0000000000 isteği gönderilir.
- **Beklenen** — HTTP 404 ve hesabın bulunamadığını açıklayan JSON hata gövdesi.
- **Gerçekleşen** — HTTP 200 ve boş gövde. İstemci bulunmayan hesabı başarılı bir sorgu olarak yorumlayabilir.
- **Yakalayan test** — `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli` (`@Tag("hata")`), koleksiyon isteği 27.
- **Teknik ve etki** — API entegrasyonu, Orta (yanlış HTTP kodu).

### H-15 · Başarılı yatırmalar ile son bakiye arasında fark

- **Gereksinim** — R-2.5.
- **Ortam ve adımlar** — Yerel Spring Boot kopyasında JMeter planı ile 0 TL bakiyeli yeni bir hesap açılır. 10 kullanıcı aynı hesaba altışar kez 1 TL yatırır. Tüm kullanıcılar bitirdikten sonra hesap sorgulanır.
- **Beklenen** — 60 başarılı yatırmadan sonra 60 TL.
- **Gerçekleşen** — Yerel denemede 60 yatırma HTTP 200 döndürdü. Son bakiye 56 TL idi. 4 TL fark gözlendi. Sonuç eşzamanlı çalışmanın zamanlamasına bağlı olabilir.
- **Kanıt** — [Yerel JMeter kaydı](../performans/sonuclar/yerel-on-deneme.csv), SonBakiye kontrolü. Canlı sunucu ölçümünde doğrulanan tutar ile bakiye eşitti.
- **Teknik ve etki** — Eşzamanlılık testi, Kritik (yanlış bakiye).

---

## 10. Sonuç ve Değerlendirme

| Test grubu | Ana grupta geçen | Hata gösteren | Toplam |
|---|---|---|---|
| Kara kutu | 31 | 10 | 41 |
| Beyaz kutu | 18 | 6 | 24 |
| Entegrasyon | 25 | 1 | 26 |
| TDD | 2 | 0 | 2 |
| Cucumber (örnekler dahil) | 12 | 5 | 17 |
| Toplam | 88 | 22 | 110 |

Bu sayılar BankAccount API için JUnit ve Cucumber çalıştırmalarını kapsar. Postman, JMeter ve ikinci depodaki tarayıcı senaryoları ayrı değerlendirildi.

### Bulguların karşılaştırılması

Kara kutu testleri özellikle 0 TL, tam bakiye ve günlük limit gibi sınırları ortaya çıkardı. Karar tablosunda gönderen ve alıcı durumlarını ayrı ayrı değiştirerek donuk veya kapalı hesaba transfer yapılabildiğini gördüm. Beyaz kutu incelemesi, önceki güne ait çekimlerin toplama katılması gibi zamanla ilgili kontrolleri sınamamı sağladı. BDD senaryoları mevcut bulguları müşteri işlemleri üzerinden tekrar doğruladı.

H-14 yalnızca HTTP yanıtı kontrol edildiğinde görüldü. Postman ile canlı serviste de aynı sonucu aldım. H-15 ise yalnızca yerel eşzamanlı çalıştırmada gözlendi. Canlı çalıştırmada bir zaman aşımı kaydedildi ancak tek başına bu durum belirli bir yazılım hatasına bağlanamaz.

### Sonraki denemede yapılacaklar

Yeniden başlasaydım aynı senaryoyu önce tek kullanıcıyla, ardından farklı kullanıcı sayılarıyla birkaç kez çalıştırırdım. Her turda son bakiyeyi işlem geçmişiyle de karşılaştırırdım. Böylece zaman aşımının olduğu durumlarda hangi işlemlerin kayda geçtiğini daha iyi değerlendirebilirdim.

---

# KISIM 2 — Selenium + Cucumber

### K2.1 Seçilen uygulama

[SauceDemo](https://www.saucedemo.com/) üzerinde giriş, sepet ve sipariş akışları sınandı. Site, demo hesaplarıyla gerçek bir ödeme yapmadan siparişin son adımına kadar ilerlemeyi sağlıyor. Her senaryo yeni bir Chrome oturumunda başlıyor. Bu sayede önceki senaryonun oturum ve sepet bilgileri sonraki testi etkilemiyor.

### K2.2 Senaryo tablosu

| Dosya | Tanım | Çalıştırma | Pozitif / negatif | Kontrol |
|---|---|---|---|---|
| giris.feature | 2 | 4 | 1 / 3 | Geçerli giriş, boş ad, boş parola, yanlış parola |
| sepet.feature | 3 | 3 | 3 / 0 | Sayaç, ürün adı, son ürünün çıkarılması |
| siparis.feature | 3 | 3 | 2 / 1 | Onay, eksik posta kodu, iptal sonrası sepet |
| Toplam | 8 | 10 | 6 / 4 | Tüm doğrulamalar geçti. |

Giriş dosyasında tek bir Scenario Outline, Examples tablosundaki üç satır için ayrı ayrı çalışır. Negatif örneklerde testin geçmesi, uygulamanın beklenen uyarıyı gösterdiği anlamına gelir.

### K2.3 Page Object Model yapısı

| Sayfa sınıfı | Sorumluluk |
|---|---|
| LoginPage | Giriş formunu açar, kullanıcı bilgilerini gönderir ve hata mesajını okur. |
| InventoryPage | Ürün kataloğunu doğrulamaya hazırlar, sırt çantasını ekler ve sepet sayacını okur. |
| CartPage | Ürün adını okur, ürünü kaldırır, sepetin boşalmasını bekler ve teslimat formunu açar. |
| CheckoutPage | Formu doldurur, iptal veya onay işlemini gerçekleştirir ve sonuç metnini okur. |

Ortak Page sınıfı bekleme ve tıklama işlemlerini yönetir. StoreSteps, Gherkin adımlarını sayfa metotlarına bağlar ve beklenen değerleri JUnit ile karşılaştırır. CucumberTestRunner, üç dosyayı features dizininden yükler.

### K2.4 Bekleme stratejisi

WebDriverWait en fazla 12 saniye bekler. Metin okunmadan önce öğenin görünürlüğü, tıklamadan önce öğenin tıklanabilir olması kontrol edilir. Son ürün kaldırılınca sepet listesinin görünür ve ürün sayısının sıfır olması beklenir. Sabit süreli Thread.sleep kullanılmadı.

### K2.5 Karşılaşılan sorunlar ve çözümler

Sepet ekranı açılmadan ürün sayısına bakılırsa boş bir sonuç yanlışlıkla başarılı sayılabilir. Bu riski azaltmak için önce sepet listesinin açıldığı doğrulandı. Teslimat formu iptal edildiğinde hem ürün adı hem sepet sayacı kontrol edildi.

Windows terminalinde bazı Türkçe karakterler soru işareti olarak göründü. Sonucu Maven test sayıları ve Cucumber HTML raporuyla karşılaştırdım. Test başarısız olursa After adımı ekran görüntüsünü rapora ekler ve tarayıcıyı kapatır.

### K2.6 Çalıştırma sonucu

Windows 11 üzerinde OpenJDK 17.0.19, Selenium 4.32.0 ve Cucumber 7.22.2 ile Chrome kullanıldı. Maven, CucumberTestRunner süresini 18,49 saniye olarak bildirdi. HTML özeti süreyi 18 saniye olarak gösterdi.

```text
mvn test
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

![Cucumber HTML raporu — 10 başarılı senaryo çalıştırması](img/cucumber-ui.webp)

Başsız çalıştırma için `mvn test "-Dheadless=true"` kullanılır. HTML çıktısı `target/cucumber.html` dosyasına yazılır.
