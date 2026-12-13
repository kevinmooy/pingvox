## Context

Teramati di `MainActivity.java`: satu `ScrollView` berisi lima kartu, tombol dan input minimal 52dp, warna indigo, serta penanganan insets. Bahasa UI dan suara sudah terpisah; pemilih chat hanya membaca daftar nama yang ditangkap dari notifikasi, bukan daftar chat WhatsApp lengkap. Perubahan yang diusulkan hanya reorganisasi UI; efektivitas di HP belum diuji.

## Goals / Non-Goals

- Capai setiap kategori dengan satu ketukan, tanpa menggulir melewati kategori lain.
- Kurangi kepadatan visual tanpa mengorbankan keterbacaan atau target sentuh.
- Bukan perombakan pembaca notifikasi, pengaturan keamanan, identitas aplikasi, atau sistem penyimpanan.

## Decisions

### Navigasi dan isi panel

Gunakan `HorizontalScrollView` native untuk bilah tab di bawah app bar; isi vertikal memakai `ScrollView` terpisah. Tab pendek sebisa mungkin terlihat semua; ketika lebar tidak cukup, tab mengalir horizontal dengan petunjuk visual berupa tab berikut yang masih terlihat sebagian. Ketukan memilih panel; seret pada bilah hanya menggulir bilah. Tidak ada gesture swipe pada isi panel, supaya tidak berkonflik dengan form, daftar, dan gesture kembali Android. Alternatif bottom nav atau satu layar dengan tombol lebih kecil ditolak: yang pertama mengambil ruang bawah dan yang kedua tetap memerlukan scroll panjang. Jangan tambahkan dependensi pager untuk perubahan ini.

| Tab | Isi utama | Aksi sekunder |
| --- | --- | --- |
| Perangkat | Status izin dan TWS, buka izin, pilih TWS | Info aplikasi, bantuan jika dibatasi, lupakan TWS |
| Suara | Bahasa aplikasi, bahasa suara, varian suara | Editor kalimat pesan dan telepon dalam bagian yang dapat dibuka |
| Chat | Pilih chat WhatsApp, jumlah pengecualian | Input manual dan hapus riwayat nama chat |

### FAB Tes suara

Gunakan FAB berlabel **Tes suara** di kanan bawah, terlihat dari ketiga tab dan membuka bottom sheet modal native dengan nama/kontak, isi pesan, pilihan putar pesan atau telepon, serta tombol hentikan. Pada layar pendek atau ketika keyboard terbuka, sheet dapat mengisi tinggi yang tersedia dan isinya bisa digulir. FAB mengikuti safe area, disembunyikan saat sheet atau keyboard terbuka, dan panel utama diberi ruang bawah agar kontrol terakhir tidak tertutup. Ukuran target minimum 48dp dan ikon audio dekoratif tidak menggantikan label. Tombol Back menutup keyboard terlebih dahulu, lalu sheet; setelah sheet ditutup fokus kembali ke FAB dan audio tes berhenti.

### Design system

UI/UX Pro Max: adaptasi **Minimalism & Swiss Style** dan palet audio gelap; rekomendasi landing page tidak diterapkan ke utilitas native. Dark-only untuk iterasi ini, seperti UI saat ini. Pakai Android sans-serif, tanpa font unduhan.

| Token | Nilai dan pemakaian |
| --- | --- |
| Latar / kartu / input | `#0F0F23` / `#1B1B30` / `#27273B` |
| Teks utama / sekunder | `#F8FAFC` / `#CBD5E1` |
| Aksen aktif | `#FDBA74` untuk indikator dan teks tab aktif; juga beri garis bawah + status selected |
| Aksi utama | `#312E81` dengan teks `#F8FAFC`; `#818CF8` untuk batas kontrol/fokus yang perlu terlihat |
| Tipografi | App bar 22sp; judul panel 20sp; label/baris 16sp; bantuan 14sp |
| Ritme | Gutter 16dp; isi kartu 16dp; jarak 8/12/16dp; radius kartu 16dp dan kontrol 12dp |
| Interaksi | Target tab dan baris minimal 48dp, ripple native, fokus terlihat, tanpa animasi wajib |

Ganti aksi yang sekarang berupa tombol penuh dengan baris nama + nilai/status, satu CTA utama per kelompok bila perlu. Kontrol utama tetap berlabel, tidak bergantung ikon atau warna. Pada layar sempit atau teks besar, susun nilai di bawah label dan biarkan aksi tes di sheet menumpuk vertikal. App bar dan tab berada di luar scroll panel, tetap dalam safe area. Scroll panel harus bisa membuat field aktif terlihat saat keyboard terbuka. Hindari tinggi tetap untuk teks terjemahan.

### State dan kompatibilitas

Default Perangkat pada peluncuran baru; kembalikan tab aktif dan posisi tiap panel saat rotasi atau perubahan bahasa. Pertahankan draft lokal antar-tab dan saat rekreasi Activity; jangan menyimpan pesan tes ke preferensi. Tab lainnya tidak menghentikan layanan notifikasi, tetapi hentikan suara tes ketika sheet ditutup atau aplikasi masuk latar. Tombol Back mengikuti Android: tutup dialog/keyboard terlebih dahulu, lalu keluar seperti sekarang. Bahasa aplikasi hanya mengubah UI; bahasa suara tidak tersentuh. Status diperbarui saat kembali dari Settings tanpa memaksa tab berpindah.

## Risks / Trade-offs

- Tab terakhir bisa tersembunyi di layar kecil → arahkan tab terpilih ke area tampak dan pastikan akses dengan ketukan serta aksesibilitas, bukan swipe saja.
- Form bisa hilang jika panel dibuat ulang → simpan draft dan state secara eksplisit; uji ganti tab, rotasi, dan ganti bahasa.
- Bahasa panjang dan ukuran font besar → tanpa crop teks kritis; uji 360dp dan 375dp, landscape, serta font sistem besar.

## Migration Plan

Tidak ada migrasi data atau perubahan izin. Uji build lokal pada data/pengaturan yang sudah ada; bila perlu rollback dengan revert perubahan UI lalu build versi yang kompatibel, tanpa menghapus data. Tidak ada upload atau update HP di tahap proposal.

## Open Questions

Tidak ada keputusan yang memblokir implementasi. Lebar bilah pada font terbesar dan hasil uji TalkBack divalidasi saat implementasi.
