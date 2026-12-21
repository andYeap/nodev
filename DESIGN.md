# DESIGN.md

> **Status:** Kontrak visual terkunci (**v2.2, Nothing OS Dot-Matrix & Monospace Full Pairing + Solid Signal Red `ON`**, lolos audit `ui-ux-pro-max` & WCAG AA), baca dokumen ini sebelum membuat atau mengubah UI, theme, widget, tile, atau komponen apa pun.

## 1. Aesthetic Thesis & Mode

- **Style:** `Nothing OS Sculptural Hardware` *(Matte Monochrome + Polarity Flip + Dotted Telemetry Ring + satu aksen Signal Red)*
- **Platform & Stack:** Android Native, Kotlin + Jetpack Compose + Material 3, plus Home Screen Widgets (`AppWidgetProvider` + `RemoteViews`: `1×1` Circle, `2×1` Capsule Pill, `2×2` Sculptural Dial) dan Quick Settings Tile (`TileService`)
- **Primary Mode:** `Operate`: layar Home bersih & ikonik berpusat pada **1 Sakelar Lingkaran Besar** untuk **Soft Toggle** satu tap; pengaturan & detail teknis masuk ke layar/sheet **Pengaturan** terpisah
- **One-Line Vibe:** Seperti sakelar perangkat keras presisi ala widget Nothing OS, tenang dalam matte monochrome, membalik polaritas secara dramatis saat aktif, dikelilingi cincin titik merah yang ikonik.

## 2. References (Adopt / Drop)

| Reference | Source / Path | Adopt | Drop |
| :--- | :--- | :--- | :--- |
| Nothing OS Widgets (referensi user) | Kawsar Ahmed, Ali Fakhruddin, Dibyalok Satpathy, Ranit Das (Dribbble Nothing OS Widgets) | Palette matte monochrome + polarity flip (hitam ↔ putih) + 1 titik sinyal merah, cincin titik presisi (*dotted telemetry ring*), widget lingkaran penuh `1×1` / kapsul `2×1` / squircle dial `2×2`, ruang kosong lapang, **pairing tipografi penuh ala referensi Ali Fakhruddin: judul/status dot-matrix uppercase (`Doto`) + body & angka monospace bersih (`JetBrains Mono`)** | Font dot-matrix untuk kalimat paragraf panjang (body panjang memakai Monospace, bukan dot-matrix), hitam murni `#000000` dengan kontras silau |
| `ui-ux-pro-max` (`jetpack-compose`, `ux`, `pro-rules.md`) | Audit lokal repo | Floor teks `>= 11.sp`/`12.sp`, WCAG AA teks `>= 4.5:1` & LED/ikon `>= 3.0:1`, persistent error + aksi recovery, `@Immutable` state, TalkBack semantics, adaptive `widthIn(max = 600.dp)` | Glow berlebih, warna neon, toast error yang hilang sendiri |

## 3. Color Tokens & Usage Ratio

- **Usage Ratio:** `95%` Matte Monochrome (kanvas, permukaan, polarity flip) / `5%` Signal Red accent & semantic states
- **Polarity:** Adaptive Light (`Matte Stone`) + Dark (`Matte Obsidian`) mengikuti tema sistem
- **Seluruh 23 pasangan warna & LED sudah diverifikasi WCAG AA (`>= 4.5:1` teks, `>= 3.0:1` LED/ikon).**

| Token | Role | Light Hex | Dark Hex | Contrast / Usage Note |
| :--- | :--- | :--- | :--- | :--- |
| `bg.canvas` | Latar utama layar | `#EFEFF2` | `#0D0E11` | Hindari putih/hitam murni yang menyilaukan |
| `bg.surface` | Permukaan matte netral (tanpa border kaku) | `#FFFFFF` | `#181A1F` | Kontras lembut terhadap `bg.canvas` |
| `bg.surfaceSubtle` | Blok command ADB, track switch nonaktif, wallpaper preview | `#E2E3E8` | `#23262E` | Permukaan sekunder tanpa border ganda |
| `bg.activeSurface` | **Polarity Flip** saat ON (dial utama, ubin aktif, CTA utama) | `#141518` | `#F3F4F6` | Teks di atasnya (`ink.onActive`): `#F5F6F8` (Light) / `#111215` (Dark), `16.88–17.02:1` |
| `ink.primary` | Judul, status `OFF`, ikon utama | `#111215` | `#F3F4F6` | `>= 15.8:1` di atas `bg.canvas` & `bg.surface` |
| `ink.secondary` | Subjudul & deskripsi | `#4E525B` | `#A3A8B2` | `>= 6.8:1` di atas `bg.canvas` & `bg.surface` |
| `ink.muted` | Eyebrow, label kecil, metadata | `#565B65` | `#8C929D` | `>= 4.8:1` di atas `bg.surfaceSubtle` |
| `border.default` | Hanya hairline divider `1.dp` & tombol sekunder | `#DCDDE2` | `#2A2D36` | **Bukan** border wajib di setiap kartu |
| `accent.signal` | Titik sinyal merah Nothing pada permukaan netral | `#D71921` | `#FF453A` | `5.18:1` (Light on `#FFFFFF`) / `5.11:1` (Dark on `#181A1F`) |
| `accent.signalSurface` | **Solid Signal Red** untuk Dial & Widget state **`ON`** | `#D71921` | `#D71921` | Ala tombol `REC` Nothing OS; langsung kontras di Light & Dark |
| `accent.onSignal` | Teks, dot-matrix glyph & ring di atas `accent.signalSurface` | `#FFFFFF` | `#FFFFFF` | **`5.18:1`** (WCAG AA lulus penuh) |
| `accent.signalOnActive` | Titik sinyal di atas `bg.activeSurface` (ubin dock / switch) | `#E5252C` | `#D71921` | `4.03:1` (Light on `#141518`) / `4.71:1` (Dark on `#F3F4F6`) |
| `semantic.warning` | State **Setup Grant** belum aktif | `#9F4A07` | `#FBBF24` | Surface: `#FEF3C7` (Light) / `#2B2110` (Dark); `5.46:1` / `9.47:1` |
| `semantic.error` | Error persisten (*read-after-write* / AAPM) | `#B91C1C` | `#F87171` | Surface: `#FEE2E2` (Light) / `#2D1416` (Dark); `5.30:1` / `6.21:1` |
| `semantic.info` | Tips OEM otomatis (Realme UI / ColorOS, Xiaomi) | `#1D4ED8` | `#60A5FA` | Surface: `#DBEAFE` (Light) / `#132238` (Dark); `5.49:1` / `6.29:1` |

## 4. Surface, Border, Icon & Dotted Ring Grammar

- **Depth Model:** **Matte Surface Stepping & Polarity Flip (`0.dp` shadow blur, `0.dp` tonal elevation)**. Kartu standar **tidak** diberi border kaku; border `1.dp` hanya dipakai untuk hairline divider, tombol sekunder, dan banner diagnostik/setup.
- **Corner Radius Scale:**
  - `radius.md`: `16.dp` (blok command ADB, tombol kompak, aksi recovery)
  - `radius.lg`: `24.dp` (kartu sekunder di Pengaturan & tile Quick Settings)
  - `radius.xl`: `28.dp` (ubin kanal dock bawah & kartu kebijakan)
  - `radius.2xl`: `32.dp` (widget `2×2` sculptural dial & siluet frame perangkat)
  - `radius.pill`: `999.dp` (dial utama `220×220.dp`, tombol utama/sekunder, widget `1×1` circle, widget `2×1` capsule)
- **Dotted Telemetry Ring Grammar:** Cincin keliling titik halus berujung bulat (`dashCap = round`, `dashes = [0.2, 8]`, `strokeWeight = 1.8–2.0.dp`), berwarna `accent.onSignal` (`alpha 0.75`) saat `ON` di atas Solid Signal Red, `ink.muted` (`alpha 0.7`, `>= 3:1` terhadap `bg.surface`) saat `OFF`, dan `semantic.warning` saat `SETUP`.
- **Dot-Matrix Display & Full Monospace Pairing (tanpa Sans-Serif):**
  - Ikon **Power** (`9×9` grid lingkaran solid) di dalam `NodevPowerDial` serta widget `1×1` Circle & `2×2` Sculptural Dial tetap memakai vektor dot-matrix (tanpa stroke) agar tajam di semua kepadatan layar Android.
  - Font dot-matrix **`Doto`** (open-source, lisensi **SIL OFL-1.1**) hanya untuk teks display **`>= 22.sp`**: status dial (`ON` / `OFF` / `SETUP`) dan brand/judul layar (`NODEV`, `SETTINGS`). Di bawah 22sp dot-matrix menutup terlalu sedikit area: pada 15sp tinta glyph `Doto` 600 hanya `0,175` dibanding `0,371` untuk `JetBrains Mono` SemiBold (diukur pada ukuran ubin), jadi judul kartu/ubin (`USB DEBUG`, `WIRELESS`, `Setup Grant`, `FULL RESET`) memakai Mono.
  - Seluruh teks body, deskripsi, subjudul, label, metadata, dan command ADB memakai **`JetBrains Mono`** (open-source, lisensi **SIL OFL-1.1**) dengan *tabular numerals* (`tnum`), **tanpa Sans-Serif**.
- **Icon Tokens (Vektor saja, nol emoji):**
  - `icon.sm = 16.dp`, `icon.md = 20.dp`, `icon.lg = 24.dp`, `icon.hero = 32.dp` (di dalam `NodevPowerDial`).
  - Stroke vektor seragam `1.8.dp–2.5.dp`, `strokeCap = Round`, `strokeJoin = Round`.
- **Non-Color Signifiers:** `ON` = Polarity Flip + titik sinyal **solid** + label `ON / AKTIF`; `OFF` = permukaan matte netral + lingkaran **hollow** + label `OFF / MATI`.

## 5. Typography Hierarchy

Gunakan pairing penuh dua font open-source (kompatibel lisensi MIT) yang di-bundle langsung di aplikasi, **tanpa Sans-Serif**:
- **Display:** **`Doto`** (SIL OFL-1.1, dot-matrix bulat khas Nothing OS) hanya `>= 22.sp`, uppercase untuk brand dan judul layar.
- **Body, Subjudul, Label & Readout:** **`JetBrains Mono`** (SIL OFL-1.1, `fontFeatureSettings = "tnum"`).
- **Catatan fallback `RemoteViews`:** Pada Home Screen Widgets (`AppWidgetProvider` + `RemoteViews`), gunakan bitmap/vektor dot-matrix untuk glyph ikonik (`ON`/`OFF`, ikon Power) atau fallback `FontFamily.Monospace` bila custom font tidak tersedia di host launcher tertentu.

| Role | Font Family | Weight | Size / Line Height | Notes |
| :--- | :--- | :--- | :--- | :--- |
| Dial Status (`ON` / `OFF` / `SETUP`) | `Doto` | `700` (Bold) | `36.sp` / `40.sp` | Tracking `-0.5.sp`, dot-matrix |
| Screen Brand (`NODEV`) | `Doto` | `600` (SemiBold) | `22.sp` / `28.sp` | Tracking `0.5.sp`, uppercase |
| Card / Tile Title (`USB DEBUG`, `WIRELESS`, `Setup Grant`, `FULL RESET`) | `JetBrains Mono` | `600` (SemiBold) | `15.sp` / `22.sp` | Tracking `0.6.sp`, `tnum`; bukan Doto karena terlalu tipis di bawah 22sp |
| Body | `JetBrains Mono` | `400` (Regular) | `13–14.sp` / `20–22.sp` | `tnum`; line-height lega agar kalimat Indonesia tetap nyaman dibaca |
| Eyebrow / Chip / Widget Meta | `JetBrains Mono` | `600` (SemiBold) | **`11.sp`** / `14–16.sp` | **Floor absolut `>= 11.sp`** (nol teks `10.sp`) |
| Mono Readout / Command | `JetBrains Mono` | `500` (Medium) | **`12.sp`** / `18.sp` | `tnum`; untuk command panjang di layar sempit boleh `11.sp` dengan scroll/wrap rapi |

## 6. Spacing & Layout Rhythm

- **Base Grid:** `4.dp` (`4 / 8 / 12 / 16 / 20 / 24 / 28 / 32`)
- **Screen Horizontal Padding:** `16.dp` (phone portrait `< 600.dp`), `24.dp` (landscape/tablet `>= 600.dp`)
- **Adaptive Content Width:** `widthIn(max = 600.dp)` terpusat horizontal pada layar lebar/tablet Android 16 (`targetSdk = 36`). Breakpoint `600.dp` dihitung dari lebar window sebelum inset `safeDrawing`; token `wideBreakpoint` dan `maxContentWidth` di `NodevDimens`.
- **Home Composition:** Ultra-lapang *single focus*. `Top Bar` (`64.dp`, brand rata kiri + titik sinyal saat `ON`, tombol Pengaturan di kanan) → grup tengah (dial, keterangan keadaan + petunjuk aksi, lalu `NodevErrorBanner` bila ada) berada di tengah ruang bebas → `Bottom Channels Dock` (2 kolom, gap `12.dp`) menempel ke dasar dengan jarak `24.dp`. Diwujudkan lewat `NodevScreen(fillHeight = true)` + `Arrangement.SpaceBetween`, sehingga di layar pendek atau font besar konten tetap bisa di-scroll dan tidak saling menimpa.

## 7. Core Reusable Components & Surfaces

Bangun fondasi ini terlebih dahulu di `app/src/main/kotlin/io/github/andyeap/nodev/ui/theme/` dan `.../ui/components/` sebelum merakit layar fitur:

- **`NodevPowerDial`**: Sakelar lingkaran utama **`220×220.dp`** (`radius.pill`) dengan **cincin titik halus `2.dp`**, ikon **Power Dot-Matrix**, dan status **`ON` / `OFF` / `SETUP`** dengan font **`Doto`**. Saat **`ON`** memakai **Solid Signal Red (`accent.signalSurface` `#D71921`) + putih `#FFFFFF` (`5.18:1`)**.
- **`NodevChannelWidgetTile`**: Ubin dock **2 kolom seimbang** (`radius.xl`, tinggi min `132.dp`), polarity flip (`bg.activeSurface`) saat aktif, ikon vektor `24.dp` + titik sinyal, judul **Mono uppercase (`15.sp`)**, dan status **`JetBrains Mono` (`12.sp`)**. Di Home ubin adalah **kontrol sungguhan** (`Role.Switch`) yang membalik satu kanal selama Developer Options menyala; saat mati ia redup (`mutedAlpha`) dan nonaktif (lihat `docs/adr/0003-ubin-kanal-home-adalah-kontrol.md`).
- **`NodevScreen`**: Kerangka semua layar: kanvas matte, `safeDrawing`, scroll, konten terpusat `maxContentWidth`, padding horizontal sesuai bagian 6, padding vertikal minimal `8.dp` agar cincin fokus tidak terpotong.
- **`NodevSwitchRow`**: Baris pengaturan seukuran kartu (`radius.lg`) berisi judul, keterangan, dan track `52×28.dp`; seluruh baris satu target sentuh `Role.Switch`.
- **`NodevSwitch`**: Pill `52×28.dp`, ON: `bg.activeSurface` + thumb `accent.signalOnActive`; OFF: `bg.surfaceSubtle` + garis `hairline` `ink.muted` (batas `>= 3:1`) + thumb `ink.muted`.
- **`NodevButton`**: `Primary` (pill `999.dp`, `52.dp`, `bg.activeSurface` + `ink.onActive`), `Secondary` (pill `999.dp`, `52.dp`, `bg.surface` + border `1.dp`), `Compact` (`16.dp`, `48.dp`).
- **`NodevErrorBanner` (Persistent Error + Recovery)**: Muncul di bawah dial ketika *read-after-write check* gagal atau **Advanced Protection Mode (AAPM)** memblokir perubahan; **tidak auto-dismiss** sampai teratasi atau user menekan **`Tutup`**, dilengkapi tombol **`Coba lagi`** (`minHeight = 48.dp`) dan **`Tutup`** dalam `FlowRow` agar turun baris, bukan terpotong, pada font besar. Pesan AAPM menyebut langkah berikutnya (matikan di pengaturan keamanan, lalu coba lagi). Kegagalan satu kanal (USB atau Wireless) punya pesan sendiri, dan `Coba lagi` mengulang kanal itu saja. Error dari Widget/QS Tile wajib dipersist agar ikut muncul saat `MainActivity` dibuka.
- **`NodevInfoBanner`**: Banner tips OEM otomatis (Realme UI / ColorOS *Disable permission monitoring*, Xiaomi *USB debugging (Security settings)*).
- **Layar Pengaturan (`Screen / 05`)**: Menampung **Debugging Sync** (default ON), **ADB Restore** (default OFF), status **Setup Grant**, serta kartu **Full Reset** + tombol `Buka Developer Options` agar layar Home tetap bersih.
- **Layar Setup (`Screen / 06`)**: Menampilkan dial kompak `SETUP` (dibaca sebagai tombol "Cek izin"), judul "Setup satu kali", blok command ADB monospace, aksi `Salin perintah` & `Cek izin`, baris status `liveRegion` ("Perintah disalin." atau "Izin belum terdeteksi..."), dan `NodevInfoBanner` tips OEM. Aksi ditumpuk vertikal saat skala font `> 1,3`.
- **Home Screen Widgets (`AppWidgetProvider` + `RemoteViews`)**:
  - **`1×1` Full Circle** (`96×96.dp`, `radius.pill`): Polarity flip + dotted ring + ikon Power + `ON`/`OFF`.
  - **`2×1` Capsule Pill** (`224×84.dp`, `radius.pill`): Knob ikon kiri + status + `ADB ON`/`ADB OFF` + titik sinyal merah.
  - **`2×2` Sculptural Dial** (`188×188.dp`, `radius.2xl`): Squircle besar Nothing OS dengan dotted ring + Power + `ON`/`OFF` + `nodev · ADB ON`.
- **Quick Settings Tile (`TileService`)**: Ikon vektor Power monokrom `24.dp`, subtitle `Aktif • ADB ON` / `Mati` / `Perlu setup` (EN: `On • ADB ON` / `Off` / `Setup required`), wajib `unlockAndRun` di lockscreen.

## 8. Motion, Interaction & Jetpack Compose Guardrails

- **Press Feedback:** Skala halus `0.97f` memakai `Modifier.graphicsLayer { scaleX = s; scaleY = s }` (tidak menggeser layout bounds / tanpa jitter) dengan `spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f)`.
- **State Transition:** Animasi polarity flip & warna dotted ring `200ms` (`FastOutSlowInEasing`). **Maksimal 1–2 elemen animasi utama** per layar (*no excessive motion*).
- **Haptic Feedback:** Klik haptik ringan saat **Soft Toggle** berhasil.
- **Reduced Motion:** Wajib menghormati pengaturan *Remove Animations* sistem (turun ke transisi instan).
- **Jetpack Compose Guardrails (`ui-ux-pro-max`):**
  - Gunakan `@Immutable` pada seluruh model UI state (`DeveloperUiState`, dsb.) dan hindari parameter mutable.
  - Semua warna, radius, dan spacing wajib diambil dari `CompositionLocal` / `NodevTheme` tokens, **nol raw hex** di layar/komponen.
  - Gunakan `remember` hanya untuk state UI lokal (bukan state bisnis).

## 9. Platform & Accessibility Floor

- **Touch Targets:** Minimum `48.dp × 48.dp` untuk semua kontrol interaktif (termasuk tombol ikon Pengaturan, tombol Kembali, dan aksi `Coba lagi` / `Tutup`).
- **Edge-to-Edge & Safe Areas:** Wajib `enableEdgeToEdge()` dengan `WindowInsets.safeDrawing` (status bar, navigation/gesture bar, display cutout) sesuai Android 16 (`targetSdk = 36`).
- **Focus Ring (keyboard/D-pad/Switch Access):** Setiap kontrol interaktif menampilkan cincin fokus `2.dp` (`focusRingWidth`) berwarna `ink.primary`, digambar `4.dp` (`focusRingGap`) di luar tepi kontrol dengan radius konsentris. Di luar tepi agar tetap terlihat pada dial `ON` yang gelap; kontras `ink.primary` terhadap kanvas `>= 3:1` di Light dan Dark. Dipasang lewat `Modifier.nodevFocusRing` sebelum `clip`/`background`. Ubin kanal di Home mendapat fokus selama aktif (Developer Options menyala).
- **Font Scaling:** Seluruh layar dibungkus scroll container yang aman hingga font scaling `200%` tanpa clipping. Teks di dalam dial dibatasi pada skala `1,3` (`dialMaxFontScale`) karena lingkarannya berukuran tetap; aksi banner turun baris; aksi Setup ditumpuk.
- **TalkBack & Semantics:**
  - Elemen dekoratif (titik LED di samping teks status, cincin titik *dotted ring*) disembunyikan dari TalkBack (`clearAndSetSemantics {}` / `contentDescription = null`).
  - Baris switch & kartu ubin menggabungkan semantik (`semantics(mergeDescendants = true)`) dengan `Role.Switch` / `Role.Button` serta state description yang jelas.
  - Ikon tanpa teks (Pengaturan, Kembali) wajib memiliki `contentDescription` deskriptif bilingual.
- **Bilingual Copy:** Semua string UI di `app/src/main/res/values/` (Inggris default) dan `.../values-in/` (Indonesia).

## 10. Anti-Patterns ("Never Do")

- Jangan menumpuk kartu form, teks `adb_enabled = 1`, dan pengaturan di layar Home, jaga Home tetap lapang & ikonik.
- Jangan pakai `ElevatedCard` atau `shadowElevation > 0.dp` (blur drop shadow merusak grammar Matte Sculptural Hardware).
- Jangan pakai border `1.dp` di setiap kartu standar (kedalaman berasal dari matte surface stepping & polarity flip).
- Jangan pakai lebih dari 1 warna aksen Signal Red atau warna neon/ungu starter Material (`#6750A4`).
- Jangan pakai `#000000` murni untuk kanvas Dark Mode atau `#FFFFFF` murni untuk kanvas utama Light Mode.
- Jangan gunakan **emoji** sebagai ikon UI atau kontrol sistem, selalu gunakan ikon vektor konsisten.
- Jangan menyembunyikan error gagal toggle di dalam Toast yang menghilang otomatis, wajib tampil persisten di `NodevErrorBanner` dengan aksi recovery.
- Jangan menggunakan ukuran teks di bawah `11.sp` (`12.sp` untuk body/readout mono).

## 11. FigCraft Blueprint & Exports

- **Source file:** `figcraft/nodev.figcraft` (3 halaman: `00 — UI Kit`, `01 — Screens`, `02 — System Surfaces`; Variable Collection `Colors` mode `Light` & `Dark`; **`design.audit`: `0` temuan `high`** pada iterasi v2.2).
- **Catatan tipografi mockup:** `figcraft/nodev.figcraft` dan seluruh 9 ekspor PNG 2× di `docs/design/*.png` sudah **sinkron penuh dengan v2.2** memakai **`Doto`** (dot-matrix, terpasang di `~/.local/share/fonts/Doto/`) untuk display/brand/judul pendek dan **`JetBrainsMono Nerd Font Mono`** (`tnum`) untuk seluruh body, subjudul, label, tombol, dan command ADB, sementara Android 16 Quick Settings Shade tetap memakai `Inter` untuk merefleksikan font sistem OS.
- **Catatan copy:** label tombol dan status berbahasa Indonesia memakai sentence case (`Coba lagi`, `Cek izin`, `Salin perintah`, `Perlu setup`). Mockup PNG di bawah dan `figcraft/nodev.figcraft` masih Title Case dan masih memakai `Doto` untuk judul ubin 15sp sampai diekspor ulang.
- **Ekspor blueprint PNG 2× (`docs/design/`):**
  - `docs/design/00-ui-kit.png`: token warna Matte Monochrome + Signal Red, skala tipografi, dotted ring grammar, dan seluruh reusable component set `Nodev*`.
  - `docs/design/01-home-on-light.png`: Home `ON` (Light: Obsidian dial + red dotted ring).
  - `docs/design/02-home-on-dark.png`: Home `ON` (Dark: Alabaster dial + red dotted ring).
  - `docs/design/03-home-off-light.png`: Home `OFF` (Light).
  - `docs/design/04-home-off-dark.png`: Home `OFF` (Dark).
  - `docs/design/05-settings-dark.png`: Layar **Pengaturan** (**Debugging Sync**, **ADB Restore**, **Setup Grant**, **Full Reset**).
  - `docs/design/06-setup-grant-light.png`: State **Setup Grant** belum aktif + command ADB & tips Realme UI / ColorOS.
  - `docs/design/07-error-aapm-dark.png`: State **Persistent Error** (*read-after-write* / AAPM) dengan aksi `Coba lagi` & `Tutup`.
  - `docs/design/08-system-surfaces.png`: Home Screen Widgets (`1×1` Circle, `2×1` Capsule Pill, `2×2` Sculptural Dial, Light & Dark) dan Quick Settings Tile Android 16 (`TileService`).
