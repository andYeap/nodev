# nodev

Utilitas Android untuk menyalakan dan mematikan Developer Options secara terprogram tanpa memicu prompt restart dari Settings bawaan.

## Language

**Developer State**:
Kondisi gabungan perangkat saat ini yang mencakup status aktif Developer Options beserta kanal USB Debugging dan Wireless Debugging.
_Avoid_: dev status, flags state

**Soft Toggle**:
Pengalihan status Developer Options secara terprogram tanpa melalui halaman Settings bawaan, sehingga menghindari prompt restart dan mempertahankan preferensi developer harian.
_Avoid_: quick switch, bypass toggle

**Debugging Sync**:
Kebijakan untuk ikut mematikan kanal USB Debugging dan Wireless Debugging setiap kali **Soft Toggle** mematikan Developer Options.
_Avoid_: adb cleanup, auto-kill adb

**Setup Grant**:
Pemberian izin modifikasi pengaturan sistem satu kali secara eksternal yang bertahan lintas reboot dan tidak bergantung pada status aktif Developer Options.
_Avoid_: root grant, activation

**Full Reset**:
Mematikan Developer Options melalui halaman Settings bawaan Android yang mereset seluruh konfigurasi developer, termasuk opsi low-level, dan dapat memicu restart perangkat.
_Avoid_: hard disable, native off

**ADB Restore**:
Kebijakan opsional yang mengingat status USB Debugging sebelum **Soft Toggle** mematikan Developer Options dan memulihkannya saat Developer Options dinyalakan kembali. Hanya USB Debugging yang sebelumnya aktif yang dinyalakan lagi; status mati tidak dipaksakan, sehingga pilihan pengguna tidak tertimpa. Snapshot dihapus setelah pemulihan terverifikasi.
_Avoid_: auto-adb, adb memory
