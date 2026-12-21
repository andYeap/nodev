# Ubin kanal di Home adalah kontrol, bukan status

Ubin **USB DEBUG** dan **WIRELESS** di Home dulu hanya menampilkan status (`enabled = false`) tetapi berpenampilan dan dibacakan sebagai switch. Pengguna mengetuknya tanpa hasil, dan TalkBack mengumumkan "switch, nonaktif". Kita memutuskan ubin itu menjadi kontrol sungguhan: mengetuknya menyalakan atau mematikan satu kanal debugging, selama Developer Options menyala.

## Considered Options

- **Status murni** (varian read-only tanpa `Role.Switch`): jujur secara semantik dan selaras dengan prinsip **Debugging Sync** (kanal mengikuti Developer Options). Ditolak karena pemilik produk memilih agar USB dan Wireless bisa diatur sendiri dari Home tanpa membuka Pengaturan Android.
- **Biarkan seperti semula**: ditolak, afordansnya menyesatkan.

## Consequences

- `NodevController.toggleChannel(channel)` menulis `adb_enabled` atau `adb_wifi_enabled`, memverifikasi lewat read-after-write, dan meminta widget serta Tile memperbarui diri. Developer Options dan snapshot **ADB Restore** tidak disentuh.
- Saat Developer Options mati ubin redup (`mutedAlpha`) dan nonaktif; **Debugging Sync** tetap mematikan kedua kanal saat Soft Toggle OFF.
- Kegagalan satu kanal disimpan sebagai **Persistent Error** yang membawa kanalnya (`UsbReadAfterWrite`, `UsbAapm`, `WirelessReadAfterWrite`, `WirelessAapm`). `Coba lagi` mengulang kanal itu saja dan tidak pernah membalik Developer Options.
- Wireless Debugging bergantung pada jaringan Wi-Fi dan otorisasi OEM, jadi penulisannya bisa diabaikan sistem. Itu ditangani sebagai kegagalan terverifikasi, bukan diasumsikan berhasil. Perilaku di perangkat fisik masih harus dicek lewat `docs/verification/realme-13-plus-android-16.md`.
