## Agent skills

### Issue tracker

Issue dan spec dilacak di GitHub Issues repo `andYeap/nodev` memakai `gh` CLI. Lihat `docs/agents/issue-tracker.md`.

### Triage labels

Memakai lima label triage kanonikal default (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`). Lihat `docs/agents/triage-labels.md`.

### Domain docs

Layout single-context (`GLOSSARY.md` dan `docs/adr/` di root repo). Lihat `docs/agents/domain.md`.

### UI & Design System

Semua layar, komponen, dan state UI WAJIB mengikuti gaya visual serta token di `DESIGN.md`. Baca `DESIGN.md` sebelum membangun atau mengubah UI apa pun, dan tegakkan seluruh aturan "Never Do" saat review.

### Pemeriksaan

Jalankan `scripts/check.sh` sebelum commit: tes unit dan kedua build di bawah batas memori, lalu satu baris `total=N failures=M` dan nama tes yang gagal.

### Coding standards

Review membaca `CODING_STANDARDS.md` untuk aturan yang butuh penilaian. Pola mekanis dijaga `DesignRulesRepoTest`.
