# Daily Scheduling Assistant

Backend REST Java 21, Spring Boot 3.5.7, Spring Data JPA/Hibernate, PostgreSQL, dan Spring AI 1.1.0. Model: `gpt-6-luna` melalui endpoint OpenAI-compatible NaraRouter.

## Kompatibilitas dependensi

- Spring Boot 3.5.x dipasangkan dengan Spring AI 1.1.x; proyek mengunci rilis 3.5.7 dan 1.1.0 agar build reproducible pada Java 21. Ini bukan klaim versi patch terbaru.
- BOM `spring-ai-bom` diimpor melalui `dependencyManagement`; starter OpenAI mengikuti versi BOM. Semua artefak rilis menggunakan Maven Central bawaan, tanpa repository milestone/snapshot.
- Maven Wrapper menggunakan Maven 3.9.9, menggantikan referensi distribusi 3.10.1 sebelumnya.
- API `ChatClient.Builder` dan `prompt().user(...).call().content()` tetap digunakan. Embedding dinonaktifkan dengan selector `spring.ai.model.embedding=none`; konfigurasi chat OpenAI-compatible tetap menggunakan `spring.ai.openai.*`.
- Verifikasi di PowerShell dengan JDK 21: `.\mvnw.cmd -U clean test`. Jika resolusi gagal, periksa koneksi/proxy/mirror Maven setempat, bukan menambahkan repository snapshot secara sembarang.
- Verifikasi Maven oleh agen belum dapat dilakukan karena Bash pada lingkungan agen mengarah ke WSL tanpa distribusi terpasang. Resolusi dependensi dan kompilasi perlu dikonfirmasi dengan perintah di atas.

## Menjalankan lokal

1. Pasang JDK 21 dan siapkan database PostgreSQL kosong.
2. `DB_URL` adalah URL JDBC PostgreSQL. `AI_BASE_URL` diisi base URL provider, bukan URL lengkap endpoint chat. Path chat digabungkan dengan base URL; sesuaikan `AI_CHAT_COMPLETIONS_PATH` dengan dokumentasi provider agar prefix versi tidak terduplikasi. Hapus baris opsional ini bila memakai default aplikasi; jangan biarkan kosong.
3. Linux/macOS: `./mvnw spring-boot:run`. Windows PowerShell/CMD: `.\mvnw.cmd spring-boot:run`.
4. Kompilasi: `./mvnw compile`. Unit test tanpa database/API key: `./mvnw test` (Windows gunakan `mvnw.cmd`). Integration context test hanya aktif jika environment variable `RUN_INTEGRATION_TESTS` bernilai `true`; membutuhkan konfigurasi database dan AI lengkap.

`ddl-auto=update` digunakan sesuai kebutuhan pengembangan. Gunakan migrasi skema terkelola untuk produksi.

## Endpoint

| Method | Path | Fungsi |
| --- | --- | --- |
| GET | `/api/plans` | Semua rencana, urut tanggal; filter opsional `?date=2026-05-10` |
| POST | `/api/plans` | Buat rencana (201 + Location) |
| GET, PUT, DELETE | `/api/plans/{id}` | Detail, ganti data rencana, hapus (204) |
| GET, POST | `/api/plans/{planId}/items` | Daftar urut jam mulai, tambah kegiatan |
| GET, PUT, DELETE | `/api/plans/{planId}/items/{itemId}` | Detail, ganti kegiatan, hapus |
| GET | `/api/ai/ping` | Memanggil model untuk uji koneksi; dapat mengonsumsi kredit |
| POST | `/api/plans/{id}/ai-recommendations` | Generate dan simpan saran (201) |
| GET | `/api/plans/{id}/ai-recommendations` | Riwayat saran, terbaru dahulu |

Body rencana:
```json
{"date":"2026-05-10","title":"Rencana belajar","notes":"Persiapan ujian"}
```

Body kegiatan:
```json
{"title":"Belajar Java","startTime":"08:00","endTime":"09:30","category":"BELAJAR","priority":"HIGH","notes":"Latihan JPA"}
```

Body generate AI opsional:
```json
{"focus":"Seimbangkan kegiatan belajar dan istirahat"}
```

## Perilaku dan keamanan

- Satu rencana per tanggal; tanggal duplikat menghasilkan 409. Tanggal/jam memakai ISO; waktu kegiatan merupakan waktu lokal pengguna, tanpa konversi zona. Timestamp pembuatan memakai UTC.
- Akhir kegiatan wajib setelah awal, tidak mendukung lintas tengah malam. Prioritas: `LOW`, `MEDIUM`, `HIGH`.
- Bentrok tidak menolak penyimpanan. Respons detail rencana dan tambah/edit kegiatan menyediakan `warnings` dengan pasangan ID. Kegiatan bersebelahan tepat di batas waktu tidak dianggap bentrok.
- Menghapus rencana juga menghapus seluruh kegiatan dan riwayatnya. Item hanya dapat diakses melalui rencana pemiliknya.
- Error memakai ProblemDetail: 400 data invalid, 404 tidak ditemukan, 409 konflik, 502 AI bermasalah. Respons error tidak membocorkan exception provider atau SQL.
- AI menerima snapshot rencana termasuk catatan, kegiatan, dan fokus. Jangan masukkan data sensitif yang tidak boleh dikirim ke provider. Panggilan AI dilakukan di luar transaksi database; saran disimpan setelah respons berhasil dan tidak otomatis mengubah kegiatan. Saran mencerminkan snapshot saat permintaan, bukan perubahan bersamaan setelahnya.
- Semua konfigurasi sensitif berasal dari environment variable. Jangan aktifkan logging HTTP wire, header authorization, atau prompt yang berisi data pribadi.
- API ini belum memiliki autentikasi, otorisasi multi-user, maupun rate limit. Gunakan hanya di lingkungan lokal/tepercaya; tambahkan perlindungan tersebut sebelum dipublikasikan (terutama endpoint AI berbayar).
.