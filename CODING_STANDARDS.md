# CODING_STANDARDS

Dibaca saat review, bukan saat implementasi. Isinya hanya keputusan yang butuh penilaian. Pola mekanis dijaga tes, jadi jangan dilaporkan ulang:

- `DesignRulesRepoTest`: angka `dp`/`sp` mentah, hex mentah, `ElevatedCard` dan elevasi, `fontSize` di bawah 11sp, em dash dan en dash di string dan dokumen.
- `StringParityTest`: kunci string EN dan ID sepadan.
- `WidgetFontFallbackTest`: fallback monospace pada widget.

Gaya visual dan daftar "Never Do" ada di `DESIGN.md`. Istilah domain ada di `GLOSSARY.md`.

## 1. Afordans sama dengan perilaku

Elemen yang tampak seperti kontrol (bentuk switch, ubin, tombol) harus bisa dioperasikan. Elemen yang hanya melaporkan keadaan tampil sebagai status. Kontrol yang sementara tidak bisa dipakai redup dan nonaktif, bukan dibiarkan terlihat hidup.

Contoh: ubin dock Home bergaya switch tetapi `enabled = false` lolos dari review sebelumnya dan baru tertangkap saat audit (ADR 0003 menjadikannya kontrol).

## 2. Status yang tampil adalah hasil baca ulang

Setelah menulis ke platform, tampilkan `readState()`, bukan nilai yang diharapkan. Penulisan yang diabaikan OS menjadi Persistent Error dengan langkah berikutnya, bukan sukses diam-diam.

Contoh: penulisan `adb_wifi_enabled` bisa diabaikan OEM. `toggleChannel` membaca ulang, lalu mencatat `WirelessReadAfterWrite`.

## 3. Setiap aksi punya hasil yang terlihat

Aksi yang tidak mengubah state tetap memberi tahu pengguna apa yang terjadi, lewat teks dan `liveRegion` agar TalkBack ikut membacakan. Haptic hanya untuk aksi yang berhasil (`Applied`).

Contoh: "Cek izin" saat izin belum ada dulu diam, sehingga Setup terasa macet. Kini ada baris status "belum terdeteksi".

## 4. Tes mengutip teks tampilan lewat resource

Tes baru, dan tes yang sedang diubah, mengambil teks dengan `context.getString(R.string.x)` alih-alih literal. Perubahan copy lalu tidak memaksa banyak tes diedit. Tes lama diubah saat disentuh, tidak dalam satu sapuan besar.

Contoh: satu perubahan pesan AAPM memaksa empat tes diubah karena masing-masing menulis ulang kalimatnya.
