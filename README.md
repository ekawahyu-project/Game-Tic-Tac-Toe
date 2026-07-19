## Preview
![preview](img/Screenshot.png)

## Fitur
- Papan 3x3 interaktif dengan highlight hover
- Deteksi menang (baris, kolom, diagonal) & seri otomatis
- Highlight sel pemenang
- Skor X / O / Draw yang tersimpan selama aplikasi berjalan
- Tombol restart untuk main ulang tanpa keluar aplikasi
- Styling terpisah penuh di `style.css` — gampang di-custom tanpa sentuh kode Java

## Tech Stack
- Java (JDK 21+)
- JavaFX (Controls, Graphics)
- CSS untuk styling UI

## Struktur Proyek
```
.
├── Main.java        # Entry point, layout utama, penghubung logic & UI
├── GameLogic.java   # Aturan main murni (board, giliran, cek menang) — tanpa dependency JavaFX
├── BoardView.java   # Komponen UI papan 3x3
├── style.css        # Semua styling (warna, spacing, hover state)
└── README.md
```

## Cara Menjalankan

### 1. Prasyarat
- JDK 21 atau lebih baru, cek dengan `java -version`
- JavaFX SDK, download di [gluonhq.com/products/javafx](https://gluonhq.com/products/javafx/) sesuai versi JDK dan OS kamu, lalu extract (contoh: `C:\javafx-sdk-24.0.2`)

### 2. Compile
```bash
javac --module-path "<path-ke-javafx-lib>" --add-modules javafx.controls -d out *.java
cp style.css out/
```

### 3. Jalankan
```bash
java --module-path "<path-ke-javafx-lib>" --add-modules javafx.controls -cp out Main
```
Ganti `<path-ke-javafx-lib>` dengan folder `lib` di dalam hasil extract JavaFX SDK, contoh `C:/javafx-sdk-24.0.2/lib`.

### 4. Lewat VS Code
Buat `.vscode/settings.json`:
```json
{
    "java.project.referencedLibraries": [
        "lib/**/*.jar",
        "C:/javafx-sdk-24.0.2/lib/*.jar"
    ]
}
```
Dan `.vscode/launch.json`:
```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Launch Main",
            "request": "launch",
            "mainClass": "Main",
            "vmArgs": "--module-path \"C:/javafx-sdk-24.0.2/lib\" --add-modules javafx.controls"
        }
    ]
}
```
Lalu jalankan `Main.java` seperti biasa lewat tombol Run.

## Lisensi
Bebas dipakai dan dimodifikasi untuk keperluan belajar.