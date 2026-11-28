# HADIR — REST API Automation Testing Framework

Framework automation testing REST API untuk aplikasi presensi & HR **HADIR**
(`https://magang.dikahadir.com`), dibangun berdasarkan dokumen
`DOKUMEN_SIT_MAGANG_DIKAHADIR_FIX.xlsx` tab **SIT API - Dashboard Admin** dan
**SIT API - Aplikasi Karyawan** (73 kasus uji).

Stack: **Java 17+ · Maven · Rest Assured · TestNG · Allure Report · Jackson · JSON Schema
Validator · AssertJ · SLF4J + Logback**.

---

## 1. Cakupan pengujian

| Aplikasi | Modul | Case ID | Jumlah |
|---|---|---|---|
| Dashboard Admin | Autentikasi | `API-ADM-AUT-001…006` | 6 |
| Dashboard Admin | Dashboard & Pending | `API-ADM-DSH-001…005` | 5 |
| Dashboard Admin | Approval Tindakan | `API-ADM-APP-001…006` | 6 |
| Dashboard Admin | Laporan | `API-ADM-REP-001…016` | 16 |
| Dashboard Admin | Management | `API-ADM-MGT-001…012` | 12 |
| Aplikasi Karyawan | Autentikasi | `API-ESS-AUT-001…005` | 5 |
| Aplikasi Karyawan | Presensi Mandiri | `API-ESS-ATT-001…006` | 6 |
| Aplikasi Karyawan | Riwayat Presensi | `API-ESS-HIS-001…003` | 3 |
| Aplikasi Karyawan | Pengajuan Izin | `API-ESS-REQ-001…004` | 4 |
| Aplikasi Karyawan | Koreksi Absensi | `API-ESS-CRK-001…004` | 4 |
| Aplikasi Karyawan | Pengajuan Sakit | `API-ESS-SCK-001…002` | 2 |
| Aplikasi Karyawan | Pengajuan Cuti | `API-ESS-CUT-001…002` | 2 |
| Aplikasi Karyawan | Pengajuan Lembur | `API-ESS-LMB-001…002` | 2 |
| **Total dokumen** | | | **73** |
| Tambahan framework | Authorization matrix `API-SEC-001…007` (7), pembanding path live `*-LIVE` (2), kontrak schema/paginasi (1), matriks validasi login via TestNG DataProvider (7 baris) | | +17 |
| **Total eksekusi** | | | **90** (84 method; 12 di antaranya group `mutation`) |

Setiap test dipetakan ke Case ID lewat anotasi `@TmsLink`, sehingga Allure dapat
menjadi bukti eksekusi per kasus SIT.

Kategori yang dicakup: positive, negative, boundary/pagination, authentication,
authorization (role & IDOR), data validation, CRUD, dan API chaining.

---

## 2. Prasyarat

- JDK 17 atau lebih baru (`java -version`)
- Maven 3.9+ (`mvn -v`)
- Akses jaringan ke target API dan ke Maven Central
- Akun uji (lihat bagian konfigurasi)

---

## 3. Struktur project

```
.
├── pom.xml
├── testng.xml                 # regresi penuh (mutation dikecualikan)
├── testng-smoke.xml           # smoke: autentikasi + dashboard + history
├── testng-mutation.xml        # hanya test yang mengubah data
├── .env / .env.example        # konfigurasi & kredensial lokal
├── .github/workflows/api-tests.yml
├── README.md
├── FINDINGS.md                # temuan deviasi dokumen vs API live
└── src
    ├── main/java/com/dikahadir/api
    │   ├── config/            # ConfigManager, Environment
    │   ├── constants/         # Role
    │   ├── endpoints/         # definisi endpoint terpusat (7 kelas)
    │   ├── specifications/    # Request/Response specification
    │   ├── clients/           # BaseApiClient + 8 feature client
    │   ├── auth/              # RSA encryptor, UserSession, SessionManager, AuthClient
    │   ├── filters/           # logging + Allure attachment dengan masking
    │   ├── models/            # request/response POJO
    │   ├── assertions/        # ApiAssertions, SchemaValidator
    │   ├── utils/             # masking, JSON, tanggal, data uji, ID resolver
    │   └── listeners/         # Allure environment + categories
    └── test
        ├── java/com/dikahadir/api/tests
        │   ├── admin/         # 5 kelas
        │   ├── employee/      # 8 kelas
        │   └── security/      # AuthorizationMatrixTest
        └── resources
            ├── schemas/       # 5 JSON Schema
            └── logback-test.xml
```

Prinsip pemisahan: **test tidak pernah** menyusun URL, header, atau payload HTTP sendiri.
Semua lalu lintas HTTP melewati `clients` + `specifications`, semua URL berada di
`endpoints`, dan semua data environment berada di `config`.

---

## 4. Konfigurasi

Nilai dibaca dengan urutan prioritas:

1. System property — `-Dbase.url=...`
2. Environment variable — `BASE_URL`, `ADMIN_EMAIL`, …
3. File `.env` di root project
4. Default framework

| Key | Env var | Keterangan |
|---|---|---|
| `base.url` | `BASE_URL` | Base URL API, tanpa `/api` |
| `environment` | `ENVIRONMENT` | `dev` / `staging` / `production` |
| `auth.admin.email` / `.password` | `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Akun Dashboard Admin |
| `auth.pkwt.email` / `.password` | `PKWT_EMAIL` / `PKWT_PASSWORD` | Akun karyawan PKWT |
| `auth.mitra.email` / `.password` | `MITRA_EMAIL` / `MITRA_PASSWORD` | Akun karyawan Mitra |
| `auth.inactive.*` | `INACTIVE_EMAIL` / `INACTIVE_PASSWORD` | Opsional, untuk `API-ESS-AUT-003` |
| `session.cookie.name` | `SESSION_COOKIE_NAME` | Default `hadir_web_magang` |
| `http.timeout.ms` | `HTTP_TIMEOUT_MS` | Default 30000 |
| `http.retry.max` | `HTTP_RETRY_MAX` | Retry untuk GET idempoten (502/503/504/timeout) |
| `http.retry.backoff.ms` | `HTTP_RETRY_BACKOFF_MS` | Backoff linear per percobaan |
| `http.log.enabled` | `HTTP_LOG_ENABLED` | Log + attachment Allure |

`.env` **tidak boleh di-commit** (sudah masuk `.gitignore`). Gunakan `.env.example` sebagai
template.

### Autentikasi yang direproduksi framework

1. `POST /api/login` dengan body `{ email, encPass, strategy: "local" }`.
2. `encPass` = password dienkripsi **RSA-OAEP** memakai public key yang dipublikasikan web
   client, lalu di-Base64 (`RsaPasswordEncryptor`).
3. Server membalas `Set-Cookie: hadir_web_magang=…` (Hapi iron, `HttpOnly`, `Secure`).
   Cookie ini **tidak dapat direkonstruksi**, sehingga ditangkap dari respons dan diputar
   ulang per request.
4. `SessionManager` menyimpan satu sesi per role dan memakainya ulang; test logout memakai
   sesi khusus agar sesi bersama tidak rusak.
5. Setiap request mengirim `User-Agent` browser, `Origin`, `Referer`, dan `Accept` karena
   edge WAF menolak signature HTTP client default dengan halaman 403.

---

## 5. Cara eksekusi

```bash
# Kompilasi
mvn clean test-compile

# Regresi penuh (mutation otomatis dikecualikan)
mvn test

# Smoke
mvn test -DsuiteXmlFile=testng-smoke.xml

# Mutation (mengubah data staging — jalankan sadar)
mvn test -DsuiteXmlFile=testng-mutation.xml

# Satu kelas / satu method
mvn test -Dtest=AdminAuthTest
mvn test -Dtest=AdminAuthTest#adminLoginWithValidCredentials

# Menyesuaikan perilaku untuk environment yang sedang lambat
mvn test -Dhttp.timeout.ms=15000 -Dhttp.retry.max=1
```

Hasil mentah Allure selalu tersedia di `target/allure-results`, termasuk ketika ada test
yang gagal (`testFailureIgnore=true`).

---

## 6. Allure Report

> **Penting:** jangan membuka `target/site/allure-maven-plugin/index.html` langsung dengan
> double-click. Allure adalah single page application yang memuat data lewat XHR, sehingga
> pada protokol `file://` browser memblokir request tersebut dan halaman berhenti di
> "Loading...". Ini bukan masalah data test.

Gunakan salah satu dari tiga cara berikut.

**A. Report single-file (bisa langsung double-click) — direkomendasikan**

```powershell
.\scripts\allure-single-file.ps1
# hasil: target/allure-report/index.html (satu file, semua data tertanam)
```

Script ini memakai Allure CLI yang sudah diunduh oleh `mvn allure:report` dan menjalankan
`allure generate --single-file`. Tanpa PowerShell:

```bash
.allure/allure-2.29.0/bin/allure generate target/allure-results -o target/allure-report --clean --single-file
```

**B. Server lokal (paling nyaman saat report sering dibuka)**

```bash
mvn allure:serve          # menyalakan server + membuka browser otomatis
```

**C. Serve folder hasil `mvn allure:report` lewat HTTP**

```bash
mvn allure:report         # -> target/site/allure-maven-plugin
python -m http.server 8080 --directory target/site/allure-maven-plugin
# buka http://localhost:8080
```

Validasi cepat bahwa report benar-benar memuat data: 62 file di
`target/allure-results/*-result.json`, 132 attachment request/response, dan pada Allure
Overview tampil 28 passed / 33 failed (25 failed + 8 broken) / 1 skipped.

Yang tersedia di report:

- Epic / Feature / Story per modul dan per Case ID (`@TmsLink`).
- Severity sesuai kolom *Severity / Priority* dokumen.
- Deskripsi skenario dan langkah assertion.
- Attachment **HTTP Request** dan **HTTP Response** untuk setiap panggilan (cookie,
  `encPass`, `token`, dan foto base64 otomatis di-mask).
- Environment information (target URL, environment, versi Java, mode eksekusi).
- Categories: **Environment / infrastructure defect** vs **Contract deviation**, sehingga
  kegagalan karena 502/504/timeout tidak tertukar dengan bug kontrak API.
- Durasi, stack trace, dan status per test.

---

## 7. CI/CD

`.github/workflows/api-tests.yml` menjalankan: checkout → JDK 17 → compile → test →
upload `allure-results` → generate report → upload `allure-report` → ringkasan di job
summary. Kredensial disediakan lewat GitHub Secrets (`ADMIN_EMAIL`, `ADMIN_PASSWORD`,
`PKWT_EMAIL`, `PKWT_PASSWORD`, `MITRA_EMAIL`, `MITRA_PASSWORD`) dan `BASE_URL` lewat
repository variable.

---

## 8. Kebijakan test data & mutation

- Test read-only aman dijalankan kapan pun.
- Test yang mengubah data diberi group `mutation` dan **tidak** ikut `testng.xml`.
- Data yang dibuat selalu berprefix `AUTO_SIT_` + timestamp unik.
- Mutasi hanya menyentuh record milik sendiri bila memungkinkan:
  - Koreksi absensi: karyawan uji membuat pengajuan → admin menyetujui/menolak (API chaining).
  - Jadwal & aturan cuti: dibuat lalu dihapus dalam test yang sama.
- Bila environment tidak memiliki record yang layak (mis. tidak ada pengajuan lembur
  pending), test **di-skip dengan alasan eksplisit** — bukan dipaksakan memakai ID palsu.
- ID placeholder di dokumen (`usr-test-delete`, `sch-test-99`, `rule-test-1`, …) tidak
  pernah diasumsikan valid; ID nyata diambil dari respons list.

---

## 9. Interpretasi hasil

Sesuai kesepakatan proyek, **test mengikuti kontrak dokumen SIT**. Bila perilaku API live
berbeda, test gagal dan perbedaan itu dicatat sebagai temuan di [`FINDINGS.md`](FINDINGS.md).
Konsekuensinya, run tidak dirancang untuk selalu hijau: merah = ada deviasi yang perlu
diputuskan (perbaiki API, atau perbarui dokumen).

Kegagalan karena infrastruktur (502/503/504/timeout) dipisahkan lewat Allure categories dan
tidak dianggap bug produk.

---

## 10. Menambah test baru

1. Tambahkan konstanta endpoint di `endpoints/` (jangan menulis URL di test).
2. Tambahkan method di feature client terkait (`clients/`).
3. Buat method test dengan anotasi `@Epic`, `@Feature`, `@Story`, `@TmsLink`,
   `@Severity`, `@Description`.
4. Gunakan assertion dari `ApiAssertions` dan `SchemaValidator`.
5. Daftarkan kelasnya di `testng.xml` (dan `testng-mutation.xml` bila mutasi).

---

## 11. Troubleshooting

| Gejala | Penyebab | Tindakan |
|---|---|---|
| `403` + halaman "Web Application Firewall" | WAF menolak User-Agent | Pastikan memakai `RequestSpecFactory` (UA browser sudah diset) |
| `Missing required configuration: auth.admin.password` | `.env` tidak ada / key salah | Salin `.env.example` menjadi `.env` lalu isi kredensial |
| `AuthenticationException: Login failed …` | Kredensial salah atau backend down | Cek manual `POST /api/login` |
| Banyak `502`/`504`/timeout | Environment staging degradasi | Ulangi run, atau naikkan `http.timeout.ms` |
| Test di-skip | Data prasyarat tidak tersedia | Lihat pesan skip di Allure |

---

## 12. Hasil eksekusi terakhir

**Tanggal:** 28 November 2026
**Perintah:**

```bash
mvn test -DsuiteXmlFile=testng.xml -Dhttp.timeout.ms=15000 -Dhttp.retry.max=1
mvn allure:report
.\scripts\allure-single-file.ps1     # -> target/allure-report/index.html (bisa double-click)
```

**Ringkasan:** `Tests run: 62, Failures: 33, Skipped: 1` → **28 PASSED**, **33 FAILED**, **1 SKIPPED**.
Suite `mutation` (12 skenario) **tidak** dijalankan pada run ini agar tidak mengubah data staging.

Distribusi kegagalan menurut kategori Allure (seluruhnya terdokumentasi di `FINDINGS.md`):

| Kategori | Jumlah | Contoh |
|---|---|---|
| Security / authorization defect | 5 | `employeeCannotReadUserManagement`, `employeeCannotReadDivisionMaster` (**critical**) |
| Contract deviation (dokumen vs API live) | 14 | `adminLoginWithoutCredentials`, `employeeLoginWithValidCredentials`, `pendingActivityCorrection` (404) |
| Input validation / robustness defect | 6 | payload login tidak valid dibalas 500 + pesan internal |
| Environment / infrastructure defect | 8 | `SocketTimeoutException` pada endpoint query berat |

Catatan penting:

- 28 test lulus, termasuk login admin, profil admin/karyawan, laporan izin/lembur/cuti/off,
  master departemen & lokasi, pagination riwayat, tampered cookie ditolak, serta pembanding
  path live `/api/shifting`.
- Kegagalan **bukan** disebabkan framework: setiap kegagalan menyertakan body respons nyata
  sebagai bukti (lihat attachment *HTTP Response* pada Allure).
- Laporan HTML siap dibuka: **`target/allure-report/index.html`** (single file, semua data
  tertanam, 132 attachment request/response). Varian multi-file di
  `target/site/allure-maven-plugin/` harus disajikan lewat HTTP (`mvn allure:serve`).
- Hasil ini adalah temuan SIT, bukan target "semua hijau": merah = deviasi yang perlu
  diputuskan (perbaiki API atau perbarui dokumen).
