# PulseView GUI Test Suite

[Sigrok PulseView](https://sigrok.org/wiki/PulseView) için macOS masaüstü test otomasyonu. JUnit 5 senaryoları Appium Mac2Driver ile uygulamanın arayüzünü kullanır. Testler PulseView’un demo cihazıyla çalışır, fiziksel bir mantık analizörü gerekmez.

**Java 17+ · Maven · JUnit 5 · Appium Mac2Driver · OpenCV**

## Arayüz nasıl test ediliyor?

```mermaid
flowchart LR
    Tests["JUnit 5 senaryoları"] --> UI["PulseViewUi"]
    UI --> Driver["Appium Mac2Driver"]
    Driver --> App["PulseView"]
    UI -->|Ekran görüntüsü| Vision["OpenCV"]
    Vision -->|Pencere koordinatı| UI
```

Düğmeler, açılır listeler ve kanal ayarları için macOS erişilebilirlik ağacındaki öğeleri kullanıyorum. PulseView’un kendi çizdiği alanlarda OpenCV ile ekran görüntüsünü inceliyorum. Dekoder etiketini HSV renk maskesiyle buluyor, analog dalga biçiminde yükselen kenarlara zaman imleçlerini yerleştiriyorum.

## Başlat

macOS, Xcode, JDK 17 veya üstü, Maven, Node.js, Appium 3 ve bir PulseView macOS derlemesi gerekir. Appium’un macOS **Erişilebilirlik** izni olmalı. `doctor` komutu sürücü ve Xcode kurulumunu kontrol eder.

```sh
appium driver install mac2
appium driver doctor mac2
appium --address 127.0.0.1 --port 4723
```

PulseView’u varsayılan konumu olan `/Applications/PulseView.app` altına yerleştir. Appium çalışırken ikinci bir terminalde, deponun kökünden testleri başlat.

```sh
mvn test -Dtest=PulseViewLaunchTest
mvn test -Dtest=TC100
mvn test
```

Appium ve PulseView olmadan Java kodunu kontrol etmek için `mvn test-compile` çalıştır.

## Test kapsamı

| Senaryo | Kontrol |
| --- | --- |
| `PulseViewLaunchTest` | Uygulamanın açılması ve erişilebilirlik ağacının okunması |
| `TC100` | Demo cihazı ve sekiz dijital kanal |
| `TC101` | Örnekleme ayarları, veri yakalama ve Run düğmesinin geri dönmesi |
| `TC102` | Yakalama sırasında kanal ayarlarının kilitlenmesi ve durdurduktan sonra desen değişimi |
| `TC200` / `TC201` | I²C dekoderi, SCL için D0 ve SDA için D1 veya D7 eşleştirmesi |
| `TC300` | Analog dalgada yükselen kenarların bulunması ve imleçlerin yerleştirilmesi |
| `TC400` | Yalnızca A0 açıkken analog veri yakalama |
| `TC401` | D1, D3 ve D5 kanallarıyla dijital veri yakalama |
| `TC402` | UART dekoderi ve RX girişinin D0’a eşlenmesi |

Demo sinyali deterministik I²C açıklama içeriği üretmiyor. I²C testleri dekoder kurulumu ve kanal eşleştirmesini doğruluyor. TC300 imleçlerin konumunu kontrol ediyor. Sayısal ölçüm metni, test edilen macOS derlemesinde erişilebilirlik ağacından güvenilir biçimde okunamıyor.

## Ayarlar ve hata ayıklama

| Ortam değişkeni | Maven özelliği | Varsayılan |
| --- | --- | --- |
| `APPIUM_SERVER_URL` | `appium.serverUrl` | `http://127.0.0.1:4723` |
| `PULSEVIEW_APP_PATH` | `pulseview.appPath` | `/Applications/PulseView.app` |
| `PULSEVIEW_BUNDLE_ID` | `pulseview.bundleId` | Boş. Verilirse uygulama yolu yerine kullanılır. |
| `PULSEVIEW_TIMEOUT_SECONDS` | `pulseview.timeoutSeconds` | `20` |

`Mac2DriverFactory` oturumu kurar. `PulseViewUi` arayüz işlemlerini, `PulseViewVision` görüntü analizini yürütür. Senaryoların ortak demo hazırlığı `ScenarioSupport` içinde. Test sırasında üretilen erişilebilirlik dökümleri `target/accessibility/`, OpenCV çıktıları `target/vision/` altında bulunur.
