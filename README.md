# dClock (`1b1v`)

**COIL Foundation** tarafından geliştirilen, butonsuz, yatay (landscape) tam ekran Kotlin + Jetpack Compose dijital saat uygulaması.

## Özellikler
- **Butonsuz Tam Ekran Arayüz:** Durum ve gezinme çubukları gizlenmiş saf siyah (`#000000`) arka plan, `FLAG_KEEP_SCREEN_ON` ekran açık tutma.
- **Yüksek Tazeleme ve Milisaniye Akışı:** `HH:mm:ss:SSS` formatında saat gösterimi.
- **Tarih ve Konum Bilgisi:** Sol üstte yerel tarih (`dd MMMM yyyy EEEE`), sağ altta IP tabanlı konum etiketi.
- **Ağ Sapma Senkronizasyonu:** HTTP `Date` başlığı üzerinden sapma hesabı; ağ erişimi yoksa yerel saate güvenli geçiş.
- **İsteğe Bağlı Ses:** Saniye geçişlerinde `app/src/main/res/raw/tick.mp3` varsa oynatma desteği.

## GitHub Actions ile Derleme ve İmzalama
`.github/workflows/android-release.yml` iş akışı; `push`, `workflow_dispatch` ve `v*` / `1b1v` etiketlerinde çalışarak imzalı **APK** ve **AAB** üretir.

### Gerekli Repository Secrets
| Secret Adı | Açıklama |
| --- | --- |
| `KEYSTORE_BASE64` | Base64 kodlanmış `.jks` / `.keystore` dosyası |
| `KEYSTORE_ALIAS` | Anahtar takma adı (alias) |
| `KEYSTORE_PASSWORD` | Keystore parolası |
| `KEY_PASSWORD` | Anahtar parolası |

## Google Play Protect Hakkında Not
- İmzasız veya debug APK'lar Google Play Protect tarafından sıkça engellenir.
- Kalıcı bir **Release Keystore** ile imzalama (GitHub Secrets üzerinden) ilk adımı çözer.
- Kişisel/kurumsal dağıtımlarda Play Protect uyarılarını en aza indirmek için tutarlı bir imzalama anahtarı kullanın, sürüm kodunu (`versionCode`) her yayında artırın ve mümkünse Play Console / kurumsal dağıtım kanalı tercih edin.

## Lisans
Bu proje **MIT Lisansı** ile lisanslanmıştır. Telif hakkı **COIL Foundation**'a aittir (`LICENSE` dosyasına bakın).
