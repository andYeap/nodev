# Kontrak Broadcast Status Peer Wireless

`nodev` menyediakan `BroadcastReceiver` eksplisit agar skrip pendamping di PC (seperti `wconnect`) dapat melaporkan nama PC yang sedang terhubung lewat Wireless Debugging. Kartu `WIRELESS` di layar Home menampilkan label tersebut selama koneksi aktif.

## Spesifikasi Intent

| Field | Nilai |
| --- | --- |
| Action | `io.github.andyeap.nodev.action.WIRELESS_PEER_STATUS` |
| Component | `io.github.andyeap.nodev/.wireless.WirelessPeerReceiver` |
| Permission | `android.permission.WRITE_SECURE_SETTINGS` |
| Extra `state` | String, wajib: `connected` atau `disconnected` (di-trim, tidak peka huruf besar/kecil) |
| Extra `host` | String, wajib dan non-blank saat `state` bernilai `connected`; di-trim sebelum disimpan |

Receiver diekspor dengan perlindungan `android.permission.WRITE_SECURE_SETTINGS` di `AndroidManifest.xml`, sehingga aplikasi biasa tanpa izin tersebut tidak dapat memalsukan nama PC. Broadcast dari shell `adb` diizinkan oleh sistem Android.

Intent dengan action lain, nilai `state` tidak dikenal, atau `state=connected` dengan `host` kosong/spasi saja akan diabaikan.

## Heartbeat dan TTL

- `nodev` menyimpan data peer lokal (`WirelessPeer`) dengan TTL **90 detik** (`WIRELESS_PEER_TTL_MILLIS = 90_000L`).
- Jika tidak ada heartbeat baru selama 90 detik, data dianggap kedaluwarsa dan kartu `WIRELESS` kembali ke status `Aktif` (atau `Mati` bila Wireless Debugging tidak aktif).
- Data peer juga langsung dihapus saat menerima `state=disconnected` atau saat Wireless Debugging dimatikan.
- Skrip `wconnect watch` mengirim heartbeat `connected` setiap **30 detik** selama perangkat masih aktif di `adb devices` (bukan pada setiap tick polling 5 detik).

## Variabel Lingkungan `wconnect`

| Variabel | Default | Fungsi |
| --- | --- | --- |
| `WCONNECT_HOST_LABEL` | `hostname -s` (fallback `uname -n`) | Label PC yang dikirim pada extra `host` |
| `WCONNECT_INTERVAL` | `5` | Interval polling mDNS dan `adb devices` dalam detik pada `wconnect watch` |
| `WCONNECT_HEARTBEAT_INTERVAL` | `30` | Interval heartbeat broadcast `connected` dalam detik pada `wconnect watch` |

Kegagalan pengiriman broadcast (misalnya `nodev` belum terpasang, perangkat sedang timeout, atau error `adb shell`) bersifat *best-effort* dan tidak menggagalkan perintah `wconnect`.

## Contoh Pemakaian

Kirim status terhubung:

```bash
adb -s <target> shell am broadcast \
  -a io.github.andyeap.nodev.action.WIRELESS_PEER_STATUS \
  -n io.github.andyeap.nodev/.wireless.WirelessPeerReceiver \
  --es state connected \
  --es host "<label>"
```

Kirim status terputus:

```bash
adb -s <target> shell am broadcast \
  -a io.github.andyeap.nodev.action.WIRELESS_PEER_STATUS \
  -n io.github.andyeap.nodev/.wireless.WirelessPeerReceiver \
  --es state disconnected
```

Jika `<label>` mengandung spasi, bungkus nilainya dengan tanda kutip tunggal di sisi remote shell (misalnya `--es host "'Work Laptop'"`).
