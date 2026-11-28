# BUILD: Professional REST API Automation Framework

Buat REST API Automation Testing Framework menggunakan Java + Maven + Rest Assured + TestNG + Allure Report. Framework harus production-ready dari sisi struktur, maintainability, reporting, dan CI/CD readiness.

## TECH STACK
- Java 17+
- Maven
- Rest Assured
- TestNG
- Allure Report
- Jackson
- JSON Schema Validator
- AssertJ
- SLF4J + Logback

## INSTRUCTIONS

### 1. Explore & Planning
- Inspect project directory, existing files, Java/Maven installation, available MCP servers, tools, and relevant skills.
- Gunakan `/init` dan `AGENTS.md` sebagai project instructions jika tersedia.
- Gunakan MCP atau tools hanya jika benar-benar membantu.
- Gunakan subagent `@explore` untuk inspeksi read-only jika diperlukan.
- Gunakan `@general` hanya untuk pekerjaan independen yang dapat dikerjakan paralel.
- Jangan menghabiskan waktu membuat dokumentasi panjang sebelum implementasi.
- Susun implementation plan singkat, kemudian lanjutkan implementasi.

### 2. Architecture

Buat struktur modular:

- config
- clients
- endpoints
- specifications
- models/requests
- models/responses
- tests
- assertions
- filters
- utils
- constants

Resources:
- config/
- testdata/
- schemas/

Pisahkan API client, test logic, configuration, dan test data.

### 3. Core Framework

Implementasikan:
- Reusable HTTP methods: GET, POST, PUT, PATCH, DELETE.
- Base Request Specification.
- Centralized endpoint management.
- Environment configuration: dev, staging, production.
- Authentication: Bearer Token, Basic Auth, API Key.
- Dynamic token extraction dan reuse.
- Request/response logging dengan sensitive-data masking.
- JSON serialization/deserialization.
- JSON Schema validation.
- API chaining.
- TestNG DataProvider.
- Test grouping dan tagging.
- Setup dan teardown.
- Reusable assertions.
- Parallel execution yang thread-safe.

Jangan hardcode credentials, token, atau base URL.

### 4. Test Scenarios

Buat contoh positive, negative, dan boundary test:

- Successful GET dan POST.
- CRUD operations.
- Missing required fields.
- Invalid data types.
- Invalid authentication.
- Unauthorized dan forbidden access.
- Invalid resource ID.
- Duplicate data.
- Invalid query parameters.
- Boundary value.
- Response schema validation.

Setiap test harus memvalidasi status code, response body, dan kontrak API yang relevan.

### 5. Allure Reporting

Integrasikan Allure TestNG dengan:
- Epic, Feature, Story.
- Severity.
- Description.
- Step.
- Request/response attachments.
- Failure stack trace.
- Execution duration.
- Environment information.
- Test categorization.

Pastikan setiap test failure dapat ditelusuri melalui Allure Report.

Sediakan command:
- `mvn clean test`
- `mvn allure:report`
- `mvn allure:serve`

Pastikan hasil Allure tetap tersedia meskipun ada test yang gagal.

### 6. CI/CD

Buat GitHub Actions workflow:
- Checkout.
- Setup JDK.
- Maven build.
- Execute tests.
- Generate Allure results.
- Upload report artifacts.

### 7. Demo Implementation

Gunakan public API atau mock API lokal untuk demonstrasi.

Minimal:
- 2 GET.
- 2 POST.
- 1 PUT/PATCH.
- 1 DELETE.
- 5 negative tests.

Jangan menggunakan endpoint fiktif sebagai endpoint aplikasi nyata.

### 8. Quality Assurance

Setelah implementasi:
- Jalankan Maven build.
- Jalankan seluruh test.
- Perbaiki compilation dan runtime errors.
- Validasi Allure results.
- Generate HTML report.
- Pastikan konfigurasi dan parallel execution berjalan dengan benar.
- Review struktur project dan hilangkan duplikasi atau abstraction yang tidak perlu.

### 9. Deliverables

Pastikan tersedia:
- Executable source code.
- pom.xml.
- testng.xml.
- Environment configuration.
- Test data.
- JSON schemas.
- Allure integration.
- GitHub Actions workflow.
- .gitignore.
- README.md.

README harus menjelaskan instalasi, konfigurasi, eksekusi test, dan pembuatan report.

## EXECUTION RULES

- Jangan berhenti setelah membuat plan.
- Jangan hanya menghasilkan boilerplate atau placeholder.
- Implementasikan dan validasi seluruh framework.
- Jangan menimpa atau menghapus file existing tanpa memeriksanya.
- Jangan mengarang hasil test.
- Jika ada tools atau MCP yang tidak tersedia, gunakan alternatif lokal yang tersedia.
- Prioritaskan implementasi yang sederhana, profesional, dan scalable.

**FINAL GOAL:** Framework API Automation Testing yang benar-benar executable, memiliki test coverage demo, menghasilkan Allure HTML Report, dan siap dikembangkan untuk menguji REST API aplikasi nyata.