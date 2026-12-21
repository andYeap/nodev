# Gunakan Nothing OS Sculptural Hardware sebagai Design System

Untuk seluruh permukaan UI `nodev` (`MainActivity`, Pengaturan, Home Screen Widgets, dan Quick Settings Tile), kita menetapkan gaya **Nothing OS Sculptural Hardware (v2.2)** adaptif Light & Dark (didokumentasikan lengkap di `DESIGN.md`): **Matte Monochrome** dengan **polarity flip** pada ubin dock aktif, **Solid Signal Red (`#D71921`)** + putih (`5.18:1`) pada sakelar dial & widget state **`ON`** (ala tombol `REC` Nothing OS), **dotted telemetry ring halus (`2.dp`)**, **ikon Power dot-matrix**, serta **pairing tipografi penuh Nothing OS** tanpa Sans-Serif: **`Doto` (dot-matrix, SIL OFL-1.1)** untuk display, brand, dan judul pendek + **`JetBrains Mono` (SIL OFL-1.1)** untuk seluruh body, subjudul, label, dan perintah ADB. Layar Home berpusat pada **1 Sakelar Lingkaran Besar (`220×220.dp`)** + 2 ubin kanal bawah, sementara konfigurasi teknis dipindahkan ke layar Pengaturan. Seluruh pasangan warna lulus WCAG AA beserta guardrail `ui-ux-pro-max`.

## Considered Options

- **Tactile Bento / Soft Industrial (v1, Teal-Stone)**: Dibangun pertama kali di FigCraft, namun **ditolak setelah evaluasi visual** karena terasa terlalu kaku seperti dashboard/form (banyak border `1.dp` dan kartu pengaturan menumpuk di layar Home) dan tombol utamanya kurang ikonik.
- **Expressive Native Material 3**: Ditolak karena lebih sulit mempertahankan identitas visual ikonik dan konsistensinya pada `RemoteViews` Home Screen Widget (`1×1` Circle / `2×1` Capsule / `2×2` Dial).
- **Swiss Editorial Minimalism**: Ditolak karena terlalu datar dan kurang memberi affordance taktil satu-tap untuk sakelar **Soft Toggle**.

## Consequences

- Semua layar mengikuti hierarki visual di `figcraft/nodev.figcraft` dan PNG blueprint `docs/design/*.png`: nol blur shadow (`0.dp`), tanpa border kaku pada kartu standar, dan tanpa tumpukan pengaturan di layar Home.
- Kegagalan **Soft Toggle** (termasuk dari Widget/QS Tile) wajib dipersist dan ditampilkan lewat `NodevErrorBanner` dengan aksi recovery (`Coba lagi`, `Tutup`), bukan hanya Toast sementara.
- Tiket fondasi `ui/theme/` dan `ui/components/` (`NodevPowerDial`, `NodevChannelWidgetTile`, `NodevSwitch`, `NodevButton`, `NodevErrorBanner`, `NodevInfoBanner`) harus dikerjakan lebih dulu sebelum merakit layar fitur.
