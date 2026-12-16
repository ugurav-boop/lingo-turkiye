# LİNGO Türkiye — Kurulum Kılavuzu

---

## YOL 1 — GitHub Actions ile APK Al (En Kolay) ✅

### Adım adım:

**1. GitHub hesabı aç (yoksa):** https://github.com

**2. Yeni repository oluştur:**
- GitHub'da "New repository" → isim ver (örn: `lingo-turkiye`) → Create

**3. Projeyi yükle:**
```bash
cd LingoTurkiye
git init
git add .
git commit -m "ilk sürüm"
git remote add origin https://github.com/KULLANICI_ADINIZ/lingo-turkiye.git
git push -u origin main
```

**4. APK'yı indir:**
- GitHub'da repo sayfasına git
- Üst menüde **Actions** sekmesine tıkla
- "Build & Release APK" iş akışını bul
- Tamamlanan iş akışına tıkla
- Altta **Artifacts** bölümünden **LİNGO-Turkiye-debug** indir
- ZIP içindeki `app-debug.apk` dosyasını telefona kopyala

**5. Telefona kur:**
- Telefon Ayarlar → Güvenlik → "Bilinmeyen uygulamalara izin ver" aç
- APK dosyasına dokun → Kur

---

## YOL 2 — Android Studio ile APK Al (Offline) 🖥️

**1. Android Studio indir:** https://developer.android.com/studio

**2. Projeyi aç:**
```
File → Open → LingoTurkiye klasörünü seç
```

**3. local.properties dosyasına SDK yolunu yaz:**
- macOS: `sdk.dir=/Users/ADINIZ/Library/Android/sdk`
- Windows: `sdk.dir=C\:\\Users\\ADINIZ\\AppData\\Local\\Android\\Sdk`
- Linux: `sdk.dir=/home/ADINIZ/Android/Sdk`

**4. Gradle Wrapper kur (ilk açılışta sorulur):**
- Android Studio'daki "Add Gradle Wrapper" bildirimine tıkla
- YA DA terminalde: `gradle wrapper`

**5. APK derle:**
```
Build → Build Bundle(s) / APK(s) → Build APK(s)
```

**6. APK nerede?**
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## PROJE YAPISI

```
LingoTurkiye/
├── .github/workflows/
│   └── build-apk.yml           ← GitHub Actions (otomatik APK)
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── assets/
│   │   └── lingo.html          ← Tüm oyun burada
│   ├── java/com/lingo/turkiye/
│   │   └── MainActivity.kt     ← WebView yönetimi
│   └── res/                    ← İkon, tema, layout
├── gradle/libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
└── local.properties
```

---

## SORUN GİDERME

**"Gradle wrapper not found" hatası:**
Terminalde proje klasöründe:
```bash
gradle wrapper --gradle-version 8.2.1
```

**GitHub Actions başlamıyor:**
- Repo → Settings → Actions → "Allow all actions" seçili olmalı

**Telefonda "Uygulama kurulmuyor" hatası:**
- Ayarlar → Güvenlik → Bilinmeyen kaynaklar → Tarayıcı veya Dosyalar için izin ver

**TDK API çalışmıyor:**
- Telefonun internet bağlantısı olduğunda otomatik çalışır
- Bağlantı yoksa offline kelime havuzu devreye girer
