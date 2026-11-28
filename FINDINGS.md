# FINDINGS — Deviasi Dokumen SIT vs API Live

Dokumen acuan: `DOKUMEN_SIT_MAGANG_DIKAHADIR_FIX.xlsx`, tab **SIT API - Dashboard Admin**
dan **SIT API - Aplikasi Karyawan**.
Target: `https://magang.dikahadir.com` (staging/magang).
Kebijakan: test mengikuti kontrak dokumen (assert-dokumen), sehingga setiap deviasi di bawah
ini muncul sebagai test **FAILED** di Allure, kecuali yang ditandai *infrastruktur*.

Seluruh temuan diverifikasi langsung terhadap API live; tidak ada data yang direkayasa.

---

## Ringkasan

| ID | Case ID | Ringkasan | Klasifikasi | Prioritas |
|---|---|---|---|---|
| F-01 | `ADM-AUT-002`, `ESS-AUT-002` | Login password salah membalas HTTP **500** (bukan 401) walau body memuat `code: 401` | Product (error mapping) | High |
| F-02 | `ADM-AUT-003` | Login tanpa kredensial membalas **500 GeneralError** + membocorkan detail internal, bukan 400 `Missing credentials` | Product (validasi + information disclosure) | High |
| F-03 | `ADM-AUT-006`, `ESS-AUT-005` | Logout membalas `{"logout":true}`, bukan `{"success":true,"message":"Berhasil logout"}` | Dokumen vs implementasi | Medium |
| F-04 | `ESS-AUT-001` | Login karyawan tidak mengembalikan `role:"karyawan"`; aktual `role:null` + `employee_type` | Dokumen vs implementasi | Medium |
| F-05 | `ADM-DSH-004`, `ADM-REP-009`, `ADM-REP-011` | **Tiga path endpoint di dokumen salah** (404/500) | Dokumen (routing) | High |
| F-06 | `ADM-MGT-004` | `/api/division` mengembalikan array polos, dokumen mengharapkan `{total,data}` | Kontrak response | Medium |
| F-07 | `ADM-MGT-001` | Operator `$sort[createdAt]=-1` memicu **500**; tanpa `$sort` endpoint normal (200, 6470 record) | Product | High |
| F-08 | Dashboard & Laporan | Endpoint query berat menggantung >60 s lalu memicu 502/504 berantai | Infrastruktur / performance | High |
| F-09 | Semua endpoint | WAF menolak User-Agent non-browser dengan halaman **403 HTML** | Infrastruktur | Info |
| F-10 | `ADM-AUT-004` | `GET /api/user` menyertakan field `token` pada body profil | Security observation | Medium |
| F-11 | Beberapa | ID di dokumen adalah placeholder yang tidak ada di environment | Kualitas dokumen | Medium |
| F-12 | Semua | Tanggal di dokumen statis (1–23 Nov 2026) → dataset kosong setelah periode lewat | Kualitas dokumen | Low |
| F-13 | `ESS-AUT-003` | Tidak tersedia akun karyawan nonaktif untuk memverifikasi 403 | Gap test data | Low |
| **F-14** | **`SEC-001`, `SEC-002`** | **Sesi karyawan dapat membaca `/api/users` (6.470 record berisi NIK, upliner) dan `/api/division`** | **Security (broken access control)** | **Critical** |
| F-15 | `SEC-004`, `SEC-005`, `SEC-007` | Akses anonim ke endpoint terproteksi membalas **500 `{"ok":false}`**, bukan 401/403 | Product (error mapping) | High |
| F-16 | `ADM-AUT-005` | `GET /api/user` tanpa cookie membalas 401 namun **body kosong `{}`** (tanpa envelope error) | Product (konsistensi) | Medium |
| F-17 | `ESS-HIS-001` | `/api/users/summary` tidak mengembalikan `success`; nama metrik berbeda dari dokumen | Kontrak response | Medium |
| F-18 | `ADM-REP-001`, `ADM-REP-009` | `/api/activity` dan `/api/shiftings` membalas **500 `{"ok":false}`** | Product | High |
| F-19 | `ADM-REP-011` | `/api/approval-business-trips` **404**; kandidat `/api/approval/business-trip` tidak 404 (menggantung) | Dokumen (routing) | Medium |

---

## Detail

### F-01 — Login password salah membalas 500

- **Dokumen**: `401 Unauthorized`, `{"name":"NotAuthenticated","message":"Email atau password salah","code":401}`.
- **Aktual**: HTTP **500**, body `{"name":"NotAuthenticated","message":"Email atau password salah","code":401,"className":"not-authenticated","errors":{}}`.
- **Bukti**: `AdminAuthTest.adminLoginWithWrongPassword` dan `EmployeeAuthTest.employeeLoginWithWrongPassword` →
  `expected: 401 but was: 500` dengan body di atas.
- **Analisis**: handler error tidak memetakan `code` Boom ke HTTP status. Client tidak dapat
  membedakan "kredensial salah" dari "server error".
- **Rekomendasi**: propagasikan status Boom; tambahkan test regresi.

### F-02 — Login tanpa kredensial: 500 + information disclosure

- **Dokumen**: `400 BadRequest`, `{"name":"BadRequest","message":"Missing credentials","code":400}`.
- **Aktual**:
  - tanpa `email` → `500 GeneralError` `"WHERE parameter \"email\" has invalid \"undefined\" value"`
  - tanpa `encPass` → `500 GeneralError` `"Illegal arguments: undefined, string"`
- **Analisis**: tidak ada validasi payload sebelum query; pesan membocorkan detail ORM/query.
- **Rekomendasi**: validasi skema request (400) dan jangan kirim pesan internal ke client.

### F-03 — Bentuk response logout

- **Dokumen**: `{"success":true,"message":"Berhasil logout"}`.
- **Aktual**: `{"logout":true}` (HTTP 200).
- **Catatan positif**: sesi benar-benar tidak dapat dipakai lagi setelah logout (cookie sama → 401).
- **Rekomendasi**: samakan bentuk response atau perbarui dokumen.

### F-04 — Role karyawan

- **Dokumen**: `{"success":true,"message":"Berhasil login","role":"karyawan"}`.
- **Aktual**: `{"success":true,"message":"Berhasil login","level":{"name":"SPV","level":3},"role":null,"isLeader":true,"employee_type":"PKWT"}`.
- **Dampak**: client yang memeriksa `role == "karyawan"` gagal; identitas karyawan harus dibaca
  dari `employee_type` / `level` / `isLeader`.

### F-05 — Tiga path endpoint di dokumen salah

| Case | Path dokumen | Hasil | Path live | Hasil |
|---|---|---|---|---|
| `ADM-DSH-004` | `/api/approval-activity-correction` | **404** (HTML) | `/api/approval/activity-correction` | melayani (lambat) |
| `ADM-REP-009` | `/api/shiftings` | **500** `{"ok":false}` | `/api/shifting` | **200**, `total: 211` |
| `ADM-REP-011` | `/api/approval-business-trips` | **404** (HTML) | `/api/approval/business-trip` | tidak 404 (menggantung, perlu verifikasi lanjutan) |

- **Bukti**: `AdminDashboardPendingTest.pendingActivityCorrection` (404), `AdminReportTest.shiftingReport`
  (500), `AdminReportTest.businessTripReport` (404), serta probe langsung terhadap kandidat path.
- **Penanganan framework**:
  - Test sesuai dokumen tetap dijalankan → menjadi bukti deviasi.
  - Ditambahkan test pembanding `API-ADM-REP-009-LIVE` pada `/api/shifting` (lulus, 200 + envelope paginasi)
    dan rantai approval koreksi memakai path live, sehingga kapabilitas produk tetap terverifikasi.
- **Rekomendasi**: perbaiki path di dokumen SIT (dan/atau sediakan alias route di API).

### F-06 — Bentuk response master divisi

- **Dokumen**: `{"total":5,"data":[…]}`. **Aktual**: array polos `[{"id":…,"company_id":…,"name":…}]`.
- **Bukti**: `AdminManagementTest.divisionList` → `JSON field 'total' must not be null`.

### F-07 — Operator sorting memicu 500

- **Dokumen**: `GET /api/users?$limit=20&$skip=0&$sort[createdAt]=-1` → 200.
- **Aktual**:
  - dengan `$sort[createdAt]=-1` → **500** `{"ok":false}` (≈8,2 s)
  - tanpa `$sort` → **200**, `{"total":6470,"limit":20,"skip":0,"data":[…]}` (≈7,7 s)
- **Bukti**: `AdminManagementTest.userList` (gagal) vs `userListWithoutSortOperator` (lulus).
- **Kesimpulan**: endpoint sehat; kegagalan berasal dari operator `$sort`.

### F-08 — Endpoint query berat menggantung (infrastruktur)

- **Gejala**: `/api/position`, `/api/sick`, `/api/approval/overtime`, `/api/approval/leave`,
  `/api/activity/izin` (kondisional), `/api/meeting-room-request`, `/api/overtime/export-overtime`,
  `/api/client/generate-report` tidak merespons >60 s; setelah itu endpoint lain membalas 502/504.
- **Bukti**: pengukuran langsung (`/api/position` 60,09 s → 502; `/api/sick` 60,17 s → 504) dan
  `SocketTimeoutException` pada 15–30 s di banyak test.
- **Dampak**: sebagian skenario Laporan/Pending menjadi *environment-blocked*, bukan bug produk.
- **Rekomendasi**: perbaiki indeks/query, wajibkan pagination, tambahkan health check & timeout server.

### F-09 — WAF menolak HTTP client default

- Tanpa User-Agent browser → **403** halaman "Web Application Firewall … Event Type signature".
- **Penanganan**: `RequestSpecFactory` selalu mengirim User-Agent browser + `Origin` + `Referer`.
- **Implikasi**: integrasi server-to-server resmi juga akan terblokir kecuali di-allowlist.

### F-10 — Field `token` pada profil

- `GET /api/user` mengembalikan `"token":"ZXlKaGJHY2lPaUpJVXpJMU5pSXNJblI1Y0NJNkltRmpZMlZ6Y3lKOS4…"`.
- **Risiko**: token ikut pada setiap pembacaan profil dan mudah tersimpan di log/report.
- **Penanganan framework**: nilai `token` di-mask pada log dan attachment Allure.

### F-11 — ID placeholder pada dokumen

`8be0ca31-…` (lembur), `b1234567-…` (cuti), `c9998888-…` (koreksi), `d1112222-…` (izin off),
`sch-test-99`, `usr-test-delete`, `rule-test-1`. Framework mengambil ID nyata dari endpoint list
dan **skip** bila tidak ada record layak — tidak pernah mengarang data.

### F-12 — Tanggal statis

Rentang `2026-11-01 … 2026-11-23` akan kosong setelah periode lewat. Framework memakai tanggal
dinamis relatif terhadap hari eksekusi.

### F-13 — Akun nonaktif tidak tersedia

`ESS-AUT-003` di-skip dengan alasan eksplisit. Aktifkan dengan mengisi `auth.inactive.email`
dan `auth.inactive.password`.

### F-14 — **Broken access control: karyawan membaca data management (CRITICAL)**

- **Dokumen (Role & Permission Matrix)**: menu *Management - User* dan *Management - Divisi*
  hanya untuk Superadmin/Admin — Leader, Client, Karyawan dilarang.
- **Aktual**: sesi akun karyawan uji (`hadirsqa1@gmail.com`, level SPV, `isLeader:true`):
  - `GET /api/users` → **200** dengan `{"total":6470,…}` memuat `nik`, `upliner_id`, `full_name`,
    `job_department`, dsb.
  - `GET /api/division` → **200** dengan seluruh master divisi.
- **Bukti**: `AuthorizationMatrixTest.employeeCannotReadUserManagement` dan
  `employeeCannotReadDivisionMaster` (keduanya gagal dengan body data lengkap).
- **Dampak**: kebocoran data pribadi karyawan (NIK, struktur atasan) ke peran yang tidak berhak.
- **Rekomendasi**: terapkan otorisasi level endpoint (bukan hanya menyembunyikan menu di UI),
  dan audit seluruh endpoint `/api/users*`, `/api/division`, `/api/departements`, `/api/position`.

### F-15 — Akses anonim membalas 500, bukan 401/403

- `GET /api/users`, `GET /api/division`, `GET /api/activity/user-last-activity` tanpa cookie →
  **500 `{"ok":false}`**.
- **Bukti**: `AuthorizationMatrixTest.anonymousCannotReadActivityReport`, `anonymousCannotCreateDivision`,
  `anonymousCannotReadLastActivity`.
- **Analisis**: penolakan tetap terjadi (tidak ada data bocor), tetapi status salah dan menyamarkan
  masalah otorisasi sebagai error server.
- **Rekomendasi**: kembalikan 401 dengan envelope error yang konsisten.

### F-16 — 401 tanpa envelope error

- `GET /api/user` tanpa cookie → HTTP 401 dengan body **`{}`**.
- **Dokumen**: `{"name":"NotAuthenticated","message":"No auth token","code":401}`.
- **Bukti**: `AdminAuthTest.adminProfileWithoutSession` (status 401 lulus, envelope gagal).

### F-17 — Bentuk response ringkasan bulanan

- **Dokumen**: `{"success":true,"data":{"total_hadir":18,"total_terlambat":1,"total_izin":0,"total_cuti":1,"total_sakit":0}}`.
- **Aktual**: `{"data":{"absent":8,"leave":0,"sick":2,"isWfh":2,"overtime":0,"late":0,"earlyLeave":0}}`.
- **Dampak**: tidak ada flag `success`; nama field berbeda (`absent` vs `total_hadir`, dst).
- **Bukti**: `EmployeeHistoryTest.monthlySummary`.

### F-18 — Endpoint laporan membalas 500

- `GET /api/activity?startDate=…&endDate=…` → **500** `{"ok":false}`.
- `GET /api/shiftings?$limit=10&$skip=0` → **500** `{"ok":false}` (lihat juga F-05: path benar `/api/shifting`).
- **Bukti**: `AdminReportTest.activityReportWithDateRange`, `activityReportMatchesPagedSchema`, `shiftingReport`.

### F-19 — Path perjalanan dinas

- Dokumen `/api/approval-business-trips` → **404**.
- Kandidat `/api/approval/business-trip` **tidak** membalas 404 (menggantung >15 s), sehingga
  kemungkinan route benar namun belum sehat. Perlu verifikasi lanjutan bersama tim backend.

---

## Catatan metodologi

- Semua status dan body di atas berasal dari respons nyata.
- Kegagalan karena 502/504/timeout dikategorikan **Environment / infrastructure defect** di Allure,
  terpisah dari **Contract deviation**.
- Test yang tidak dapat dijalankan karena data prasyarat tidak tersedia dilaporkan sebagai
  **SKIPPED** dengan alasan eksplisit, bukan PASSED palsu.
