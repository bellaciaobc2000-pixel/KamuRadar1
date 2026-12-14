# KamuRadar - İlk sürüm (v0.1)
Klasörler:
- backend/  : Python toplayıcı + API (bilgisayarda/sunucuda çalışır)
- android/  : Android Studio projesi (Kotlin + Jetpack Compose)

## Backend'i çalıştırma
1. Python 3.10+ kurun.
2. `cd backend` ; `pip install -r requirements.txt`
3. `python collector.py`  (ilanları toplar, kamuradar.db oluşturur)
4. `python api.py`        (http://localhost:8000/api/ilanlar)
Toplayıcıyı günde birkaç kez çalıştırın (cron / zamanlanmış görev).

## Android
1. Android Studio'yu açın -> Open -> android klasörü.
2. app/build.gradle.kts içindeki API_BASE_URL değerini kendi sunucu adresinizle değiştirin.
   Emülatörde bilgisayarınız için: http://10.0.2.2:8000/
3. Run tuşuna basın.

## Durum (dürüst not)
- ilan.gov.tr: sitemap tabanlı toplayıcı yazıldı. Detay sayfası ayıklama kuralları gerçek ilan HTML'iyle test EDİLMEDİ; ilk çalıştırmada loglara bakılmalı.
- ÖSYM, Kariyer Kapısı, İŞKUR: toplayıcıda yer tutucu var, ÇALIŞMIYOR (sources.py içinde enabled=False).
- Bulunamayan alanlar boş kalır, uygulamada "Belirtilmemiş" görünür.

## v0.1.1 güncellemeleri
- Parser gerçek ilan metinleriyle (Savunma Sanayii, Karayolları, İçişleri) denendi: tarih (20 Kasım 2026 ve 03/12/2026 biçimleri) ve kadro sayısı doğru çıkıyor. Kurum/şehir "İlan Sahibi" ve "Şehir" alanlarından okunur; sayfa HTML'i canlı çalıştırmada doğrulanmalı.
- Keşif artık kategori listesi + sitemap. Sitemap'in içeriği 2025 tarihli ve eski kimlikler (1,97 milyon) içeriyordu; güncel ilanlar 2,28-2,32 milyon aralığında. Bu yüzden sitemap tek başına kullanılmaz.
- Bulunan ilan yoksa "kaynak_saglik" tablosuna uyarı yazılır (/api/saglik).
- API adresi: `gradle assembleDebug -PAPI_BASE_URL=https://alanadiniz.com/`
- APK: GitHub'a yükleyin; Actions > Build APK > çalıştırın, APK "Artifacts" altında çıkar.
- Gizlilik politikası taslağı: PRIVACY_POLICY.md
- Henüz yok: bildirimler (Firebase hesabı gerekir), imzalı release anahtarı, canlı sunucu.
