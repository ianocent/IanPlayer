# Stream Auto-Quality by Search-Time Signal

Date: 2026-11-30
Status: Approved

## Intent

Stream tab harus tetap memutar lagu saat sinyal lemah (mis. dipakai di mobil
yang bergerak). Kualitas audio diturunkan otomatis tanpa menu pilihan kualitas.

Keputusan kualitas diambil **satu kali saat search dijalankan**. Semua lagu dari
hasil search itu memakai tier tersebut saat diputar, walaupun sinyal berubah
setelahnya.

## Goals

- Ukur kualitas jaringan sekali per eksekusi search di tab Stream.
- Pilih tier audio (LOW / MEDIUM / HIGH) dari hasil ukur itu.
- Semua lagu hasil search tersebut di-resolve dan diputar pada tier yang sama,
  termasuk lagu yang di-resolve belakangan (tap, prefetch, URL kedaluwarsa).
- Tanpa UI/setting kualitas baru; sepenuhnya otomatis.
- Cache stream URL memisahkan entri per tier.

## Non-goals

- Adaptasi/upgrade kualitas di tengah lagu.
- Deteksi stall berkepanjangan lalu re-resolve otomatis.
- Perubahan pada mode video (`ianvideo://`) dan unduhan manual.
- UI indikator kualitas.

## Constraints

- Satu instance `YTMusicRepository` dipakai bersama `MusicViewModel` dan
  `PlayerGateway`, jadi state tier bisa dibagi di dalam repository/policy.
- Cache URL saat ini key-nya hanya `videoId`; harus jadi `(videoId, tier)`.
- `AppDatabase` sudah memakai `fallbackToDestructiveMigration()`, jadi perubahan
  skema cache aman (data cache boleh hilang).
- Butuh permission `ACCESS_NETWORK_STATE` untuk cek jaringan tervalidasi.

## Approach

Satu probe kecil dijalankan **paralel** dengan request search (setelah debounce
400 ms). Hasil probe menentukan tier. Sebelum `onSearchSettled`/pre-resolve,
probe di-await supaya tier sudah pasti. Search result tetap muncul streaming
via `onPartial` seperti sekarang.

### Probe

- Cek `ConnectivityManager`: tanpa network tervalidasi → langsung LOW.
- Unduh ±128 KB aset dari CDN YouTube (`i.ytimg.com`) dengan batas 2,5 detik.
- Hitung `kbps = bytes * 8 / 1000 / detik`, lalu kalikan faktor aman 0,7
  (throughput burst tidak sama dengan throughput stabil).
- Timeout / koneksi gagal → LOW. Error HTTP tapi jaringan hidup → MEDIUM.
- Mapping awal: ≥ 400 kbps → HIGH, ≥ 180 kbps → MEDIUM, sisanya LOW.
- Tidak dipersist; satu probe per search. (Detail aset, ukuran, dan angka
  ambang boleh disetel saat implementasi.)

### Pemilihan format

- HIGH: perilaku sekarang (`pickBestAudioFormat`, opus diutamakan).
- MEDIUM: format audio terbaik ≤ 192 kbps, opus diutamakan.
- LOW: format audio terbaik ≤ 96 kbps, opus diutamakan.
- Kalau tidak ada format di bawah cap, ambil bitrate terendah yang tersedia.

### Penempelan tier ke list

- `PlaybackQualityPolicy` (singleton di layer data) menyimpan:
  - `sessionTier`: hasil probe search terakhir;
  - `tierByVideoId`: peta `videoId → tier`.
- Saat search settle, tier di-assign ke **semua** videoId hasil search.
- `resolveStreamUrl(song)` memakai tier eksplisit (dari pre-resolve) atau
  `tierByVideoId[remoteId]`, fallback `sessionTier`, fallback MEDIUM.
- Dengan begitu tap, prefetch, dan re-resolve URL kedaluwarsa tetap konsisten
  dengan tier list asalnya.

### Cache

- In-memory cache key: `"videoId|tier"`.
- Room: `CachedStreamUrl` mendapat kolom `tier`, primary key gabungan
  `(videoId, tier)`; versi database dinaikkan satu.

## What's left to the builder

- Verifikasi aset probe yang stabil dan ukurannya di `i.ytimg.com`.
- Kalibrasi angka ambang setelah uji di jaringan nyata.
- Putuskan apakah hasil probe perlu di-cache singkat (±15 detik) untuk menahan
  ketikan cepat; default: tidak.

## Verification

- Unit test mapping throughput → tier.
- Unit test pemilihan format untuk tiap tier.
- Unit test key cache `(videoId, tier)`.
- Manual: mode pesawat → search → semua lagu main LOW; Wi-Fi kencang → HIGH.
