# VoiceNotify: WhatsApp Voice Notification

Aplikasi Android 13+ yang membacakan preview pesan WhatsApp/WhatsApp Business dan mengumumkan panggilan masuk dari notifikasi yang didukung. Pembacaan otomatis hanya berjalan saat layar mati dan audio media diarahkan ke TWS pilihan.

## Cara pakai

1. Unduh `VoiceNotify.apk` dari GitHub Releases, lalu instal.
2. Di aplikasi, beri izin akses notifikasi dan pilih TWS yang sudah tersambung dengan Audio media aktif.
3. Pilih suara Indonesia offline. Kalau belum tersedia, unduh dari pengaturan Text-to-Speech Android.
4. Gunakan Tes suara untuk mencoba pesan atau telepon. Tes manual memakai output audio saat ini, termasuk speaker.
5. Gunakan `{nama}` dan `{pesan}` untuk mengatur kalimat. Daftar pengecualian menerima satu nama chat per baris dan hanya mematikan pembacaan suara, bukan notifikasi WhatsApp.

Aplikasi tidak menyimpan isi pesan, tidak meminta izin Internet, dan tidak memakai Aksesibilitas. Pilihan kontak untuk tes menggunakan pemilih kontak sistem, tanpa meminta izin membaca seluruh daftar kontak.

## Build lokal (Windows / Git Bash)

Butuh JDK, Android SDK Platform 35, Android SDK Build Tools 36.1.0 dan `rg` (ripgrep). Jalankan `bash build.sh`. Script menjalankan tes Java lalu menghasilkan APK di `dist/VoiceNotify.apk`, ditandatangani dengan kunci lokal yang dibuat di `build/`. Jangan commit kunci itu. APK dari build sendiri tidak bisa menggantikan APK bertanda tangan lain tanpa uninstall.
