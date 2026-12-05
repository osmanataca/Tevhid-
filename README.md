# Tevhid — Kilit Ekranı & Özelleştirilebilir Widget Uygulaması

**Her kilit açılışında yeni bir ayet.**

## GitHub Üzerinden APK Oluşturma

Bu depo, her `push` işleminde ve manuel tetiklemede otomatik olarak APK üreten bir **GitHub Actions** iş akışı (`.github/workflows/build-apk.yml`) içerir:

1. Projeyi kendi GitHub deponuza gönderin (`git push`).
2. GitHub'da **Actions** sekmesine girin ve **Build Android APK** iş akışının tamamlanmasını bekleyin (veya **Run workflow** ile manuel başlatın).
3. İş akışı sayfasının altındaki **Artifacts** bölümünden **`Tevhid-debug-apk`** dosyasını indirip Android cihazınıza kurun.

### İmzalı Release APK (İsteğe Bağlı)

Release APK üretmek isterseniz GitHub deponuzda **Settings → Secrets and variables → Actions** altına şu gizli değişkenleri ekleyebilirsiniz:
- `KEYSTORE_BASE64`: `.jks` anahtar deponuzun base64 çıktısı (`base64 -w0 my-upload-key.jks`)
- `STORE_PASSWORD`: Keystore parolası
- `KEY_PASSWORD`: Key (`upload`) parolası

`v*` formatında bir etiket (`git tag v1.0.0 && git push --tags`) gönderdiğinizde APK otomatik olarak GitHub Releases sayfasına da eklenir.

## Yerel Ortamda Derleme

```bash
base64 -d debug.keystore.base64 > debug.keystore
chmod +x gradlew
./gradlew :app:assembleDebug
```

Çıktı yolu: `app/build/outputs/apk/debug/app-debug.apk`
