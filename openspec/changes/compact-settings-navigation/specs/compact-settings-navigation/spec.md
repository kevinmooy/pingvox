## ADDED Requirements

### Requirement: Navigasi tiga panel
VoiceNotify SHALL menampilkan tab Perangkat, Suara, dan Chat dalam bilah horizontal di bawah app bar. Hanya isi panel aktif yang ditampilkan dan dapat digulir vertikal.

#### Scenario: Bilah tab tidak muat
- **WHEN** layar atau ukuran teks membuat sebagian tab tidak muat
- **THEN** pengguna dapat menggulir bilah ke kiri atau kanan, memilih tab dengan ketukan, dan tab terpilih masuk ke area terlihat.

### Requirement: Kontrol ringkas dan dapat diakses
Antarmuka SHALL memakai baris pengaturan berlabel dengan target sentuh minimal 48dp, indikator aktif selain warna, dan safe area untuk bilah sistem dan keyboard.

#### Scenario: Mengedit pada layar sempit
- **WHEN** keyboard terbuka saat pengguna mengedit kalimat pada layar kecil dengan font besar
- **THEN** field yang fokus tetap bisa ditampilkan lewat scroll panel dan isi tidak memerlukan scroll horizontal.

### Requirement: Draft serta pengaturan tetap terpisah
Perpindahan tab dan rekreasi Activity SHALL mempertahankan tab aktif, posisi panel, serta draft yang belum disimpan tanpa menerapkan perubahan ke pengaturan permanen. Bahasa UI dan suara SHALL tetap independen.

#### Scenario: Draft tidak hilang atau tersimpan diam-diam
- **WHEN** pengguna mengetik draft kalimat, pindah tab, lalu memutar layar dan kembali ke Suara
- **THEN** draft tetap terlihat dan layanan masih memakai kalimat yang terakhir disimpan.

#### Scenario: Bahasa aplikasi diubah
- **WHEN** pengguna mengubah bahasa aplikasi ke Indonesia sementara bahasa suara Inggris
- **THEN** label UI berubah ke Bahasa Indonesia dan suara Inggris tetap terpilih.

### Requirement: Fungsi pembacaan tidak berubah
Reorganisasi UI SHALL mempertahankan pengaturan TWS, izin notifikasi, pengecualian, dan syarat pengumuman otomatis yang berlaku. Tes manual SHALL berhenti ketika panel tes ditutup atau aplikasi masuk latar.

#### Scenario: Kembali dari setelan izin Android
- **WHEN** pengguna kembali dari setelan izin Android
- **THEN** status izin diperbarui tanpa mengganti tab aktif.

### Requirement: Tes suara dapat dibuka dari semua tab
VoiceNotify SHALL menyediakan FAB berlabel Tes suara pada semua tab, membuka panel tes modal tanpa berpindah tab, dan tidak menutupi kontrol panel aktif.

#### Scenario: Membuka dan menutup tes suara
- **WHEN** pengguna mengetuk FAB dari tab Chat, memutar suara, lalu menutup panel tes
- **THEN** audio tes berhenti, tab Chat dan posisi scroll tetap, serta akses notifikasi tetap aktif.

#### Scenario: Keyboard pada panel tes
- **WHEN** pengguna mengetik pesan percobaan di layar kecil
- **THEN** field yang fokus dapat digulir ke area terlihat dan FAB tidak menutupi sheet atau keyboard.
