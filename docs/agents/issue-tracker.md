# Issue tracker: GitHub

Issue dan spec untuk repo ini tinggal sebagai GitHub Issues. Gunakan `gh` CLI untuk semua operasi.

## Konvensi

- **Buat issue**: `gh issue create --title "..." --body "..."`. Gunakan heredoc untuk body multi-baris.
- **Baca issue**: `gh issue view <number> --json number,title,body,labels,comments`.
- **Daftar issue**: `gh issue list --state open --json number,title,body,labels,comments --jq '[.[] | {number, title, body, labels: [.labels[].name], comments: [.comments[].body]}]'` dengan filter `--label` dan `--state` yang sesuai.
- **Jadikan issue sebagai sub-issue dari parent**: `gh issue create --parent <parent> ...`, atau `gh issue edit <parent> --add-sub-issue <child>` setelahnya (`gh` 2.94+). Untuk `gh` versi lama: `gh api --method POST repos/<owner>/<repo>/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>` (database id, seperti pada **Blocking** di bawah). Tanpa sub-issues, taruh `Part of #<parent>` di bagian atas body child.
- **Blocking**: **dependensi issue native** milik GitHub, representasi kanonikal yang terlihat di UI. Tambahkan edge dengan `gh issue create --blocked-by <n>,<n> ...` atau `gh issue edit <child> --add-blocked-by <blocker>` (`gh` 2.94+). Untuk `gh` versi lama: `gh api --method POST repos/<owner>/<repo>/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`, di mana `<blocker-db-id>` adalah **database id** numerik milik blocker (`gh api repos/<owner>/<repo>/issues/<n> --jq .id`, _bukan_ `#number` atau `node_id`). Jika dependensi tidak tersedia, gunakan fallback baris `Blocked by: #<n>, #<n>` di bagian atas body child. Sebuah tiket dianggap unblocked saat semua blocker-nya sudah ditutup.
- **Hitung blocker yang masih open**: `gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by` (hanya blocker yang open; 0 berarti siap dimulai). `gh issue view <n> --json blockedBy` juga mencantumkan blocker yang sudah ditutup, jadi filter dulu: `--jq '[.blockedBy.nodes[] | select(.state == "OPEN")] | length'`.
- **Komentar di issue**: `gh issue comment <number> --body "..."`
- **Pasang / hapus label**: `gh issue edit <number> --add-label "..."` / `--remove-label "..."`
- **Tutup issue**: posting penjelasannya dengan `gh issue comment <number> --body "..."`, lalu `gh issue close <number>`. Pada issue yang sudah tertutup, `gh issue close --comment` membuang komentarnya dan tetap mengembalikan exit 0.

Simpulkan repo dari `git remote -v`; `gh` melakukan ini otomatis saat dijalankan di dalam hasil clone.

Buat issue hanya ke repo milik user sendiri. Jangan pernah membuat issue ke `mattpocock/skills` (repo asal skill-skill ini) kecuali user memang pemiliknya. Di dalam fork, `gh` bisa default ke parent upstream, jadi sebelum `gh issue create` pertama di sebuah sesi, cek targetnya dengan `gh repo view --json nameWithOwner` dan konfirmasi ke user jika itu bukan repo mereka.

## Pull request sebagai permukaan triage

**PRs as a request surface: no.** _(Ubah ke `yes` jika repo ini memperlakukan PR eksternal sebagai feature request; `/triage` membaca flag ini.)_

Saat diset ke `yes`, PR berjalan melewati label dan state yang sama dengan issue, menggunakan padanan `gh pr`:

- **Baca PR**: `gh pr view <number>`, lalu `gh pr view <number> --comments` (di luar TTY, `--comments` hanya mencetak komentar, bukan body), dan `gh pr diff <number>` untuk diff-nya.
- **Daftar PR eksternal untuk triage**: `gh api --paginate 'repos/{owner}/{repo}/pulls?state=open' --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`.
- **Komentar / label / tutup**: `gh pr comment`, `gh pr edit --add-label`/`--remove-label`, `gh pr close`.

GitHub berbagi satu ruang nomor untuk issue dan PR, jadi `#42` telanjang bisa merujuk salah satunya: selesaikan dengan `gh pr view 42` dan fallback ke `gh issue view 42`.

## Saat skill berkata "publish to the issue tracker"

Buat sebuah GitHub issue.

## Saat skill berkata "fetch the relevant ticket"

Baca seperti di bagian **Baca issue** di atas.

## Operasi wayfinding

Digunakan oleh `/wayfinder`. **Peta (map)** adalah satu issue dengan **child** issue sebagai tiket-tiketnya.

- **Map**: satu issue berlabel `wayfinder:map`, berisi body Notes / Decisions-so-far / Fog. `gh issue create --label wayfinder:map`.
- **Child ticket**: sebuah issue yang ditautkan ke map sebagai GitHub sub-issue (lihat **Jadikan issue sebagai sub-issue dari parent**). Jika sub-issue tidak aktif, tambahkan child ke task list di body map dan taruh `Part of #<map>` di bagian atas body child. Label: `wayfinder:<type>` (`research`/`prototype`/`grilling`/`task`). Begitu diklaim, tiket di-assign ke dev yang mengerjakannya.
- **Blocking**: lihat **Blocking** di bagian Konvensi.
- **Query frontier**: daftarkan sub-issue open milik map yang tidak punya assignee dan tidak punya blocker open, sesuai urutan map; yang pertama menang. `gh api --paginate repos/{owner}/{repo}/issues/<map>/sub_issues --jq '.[] | select(.state == "open" and (.assignees | length) == 0 and .issue_dependencies_summary.blocked_by == 0) | "#\(.number) \(.title)"'`. Tanpa sub-issue, baca child dari task list map sebagai gantinya, dan buang yang punya assignee atau punya issue open di baris `Blocked by`-nya.
- **Claim**: `gh issue edit <n> --add-assignee @me`, tulisan pertama di sesi tersebut.
- **Resolve**: `gh issue comment <n> --body "<answer>"`, lalu `gh issue close <n>`, lalu tambahkan context pointer (intisari + link) di bawah heading `## Decisions so far` di map.
