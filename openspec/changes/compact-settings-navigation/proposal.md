## Why

Lima kartu VoiceNotify v0.3.2 berada dalam satu halaman panjang. Pengguna harus melewati pengaturan lain untuk mencapai tes suara atau pengecualian chat. Membagi layar berdasarkan tujuan lebih efektif daripada mengecilkan semua tombol.

## What Changes

- Buat tab horizontal tetap di bawah judul: **Perangkat · Suara · Chat**. Bilahnya dapat digeser, dan setiap tab bisa dibuka dengan ketukan.
- Tambahkan FAB **Tes suara** di kanan bawah untuk membuka panel tes dari tab mana pun.
- Tampilkan satu panel pada satu waktu, dengan scroll vertikal hanya di dalam panel aktif.
- Kelompokkan bahasa aplikasi dan suara di panel Suara tanpa menyatukan pilihan keduanya. Pindahkan bantuan izin ke pengungkapan opsional.
- Gunakan baris pengaturan ringkas, bukan tumpukan tombol besar; target sentuh tetap minimal 48dp.
- Pertahankan izin, pengaturan, ID aplikasi, dan cara kerja pembacaan notifikasi.

## Capabilities

### New Capabilities

- `compact-settings-navigation`: Navigasi tiga panel dan FAB tes suara, tampilan padat yang dapat diakses, dan pemeliharaan state ketika berpindah tab. Ini adalah spesifikasi pertama untuk UI pengaturan, bukan penambahan fitur pembacaan pesan.

### Modified Capabilities

Tidak ada; belum ada spesifikasi baseline OpenSpec.

## Impact

Kode UI Android native di `MainActivity.java` dan teks di `InterfaceText.java`; bisa ditambah helper UI lokal. Tidak perlu library UI baru, perubahan `Reader.java`, izin baru, atau distribusi APK dalam perubahan perencanaan ini.
