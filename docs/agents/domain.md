# Domain Docs

Cara skill-skill engineering mengonsumsi dokumentasi domain repo ini saat mengeksplorasi codebase.

## Sebelum mengeksplorasi, baca ini

- **`GLOSSARY.md`** di root repo, atau
- **`GLOSSARY-MAP.md`** di root repo jika ada: file ini menunjuk ke satu `GLOSSARY.md` per konteks. Baca setiap yang relevan dengan topik.
- **`docs/adr/`**: baca ADR yang menyentuh area yang akan kamu kerjakan. Di repo multi-context, cek juga `src/<context>/docs/adr/` untuk keputusan yang khusus konteks tersebut.

Jika file-file ini belum ada, **lanjutkan saja tanpa komentar**. Jangan menyoroti ketidakhadirannya; jangan menyarankan untuk membuatnya di awal. Skill `/domain-modeling` (yang dicapai lewat `/grill-with-docs` dan `/improve-codebase-architecture`) membuatnya secara malas (lazy) ketika istilah atau keputusan benar-benar ditetapkan.

## Struktur file

Repo single-context (sebagian besar repo):

```
/
├── GLOSSARY.md
├── docs/adr/
│   ├── 0001-event-sourced-orders.md
│   └── 0002-postgres-for-write-model.md
└── src/
```

Repo multi-context (ditandai dengan adanya `GLOSSARY-MAP.md` di root):

```
/
├── GLOSSARY-MAP.md
├── docs/adr/                          ← keputusan tingkat sistem
└── src/
    ├── ordering/
    │   ├── GLOSSARY.md
    │   └── docs/adr/                  ← keputusan spesifik konteks
    └── billing/
        ├── GLOSSARY.md
        └── docs/adr/
```

## Gunakan kosakata dari glossary

Saat output-mu menyebut suatu konsep domain (di judul issue, usulan refactor, hipotesis, nama test), gunakan istilah sesuai definisi di `GLOSSARY.md`. Jangan bergeser ke sinonim yang secara eksplisit dihindari oleh glossary.

Jika konsep yang kamu butuhkan belum ada di glossary, itu sebuah sinyal: antara kamu sedang mengarang bahasa yang tidak dipakai proyek (pertimbangkan ulang) atau memang ada celah nyata (catat untuk `/domain-modeling`).

## Tandai konflik ADR

Jika output-mu bertentangan dengan ADR yang sudah ada, tampilkan secara eksplisit alih-alih menimpanya diam-diam:

> _Bertentangan dengan ADR-0007 (event-sourced orders), tetapi layak dibuka kembali karena…_
