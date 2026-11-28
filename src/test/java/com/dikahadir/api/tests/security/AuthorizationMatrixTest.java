package com.dikahadir.api.tests.security;

import com.dikahadir.api.auth.AuthClient;
import com.dikahadir.api.clients.SecurityProbeClient;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.endpoints.ApprovalEndpoints;
import com.dikahadir.api.endpoints.AttendanceEndpoints;
import com.dikahadir.api.endpoints.ManagementEndpoints;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatusIn;

/**
 * Supplemental authorization matrix required by the framework standard: every protected
 * admin capability must reject an employee session, and every protected endpoint must
 * reject anonymous and tampered sessions.
 */
@Epic("HADIR SIT API")
@Feature("Keamanan & Otorisasi")
public class AuthorizationMatrixTest {

    private final SecurityProbeClient employeeProbe = new SecurityProbeClient(Role.EMPLOYEE_PKWT);
    private final SecurityProbeClient anonymousProbe = new SecurityProbeClient(null);

    @Test(groups = {"security"})
    @Story("Karyawan tidak boleh membaca data pengguna")
    @TmsLink("API-SEC-001")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi sesi karyawan ditolak saat mengakses endpoint management user.")
    public void employeeCannotReadUserManagement() {
        Response response = employeeProbe.get(ManagementEndpoints.USERS);

        assertStatusIn(response, 401, 403);
    }

    @Test(groups = {"security"})
    @Story("Karyawan tidak boleh membaca master divisi")
    @TmsLink("API-SEC-002")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi sesi karyawan ditolak saat mengakses master data divisi admin.")
    public void employeeCannotReadDivisionMaster() {
        Response response = employeeProbe.get(ManagementEndpoints.DIVISION);

        assertStatusIn(response, 401, 403);
    }

    @Test(groups = {"security", "mutation"})
    @Story("Karyawan tidak boleh melakukan approval")
    @TmsLink("API-SEC-003")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi sesi karyawan ditolak saat mencoba menyetujui lembur milik orang lain.")
    public void employeeCannotApproveOvertime() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("is_approved", true);

        Response response = employeeProbe.patch(
                ApprovalEndpoints.OVERTIME_BY_ID,
                Map.of("id", UUID.randomUUID().toString()),
                body);

        assertStatusIn(response, 401, 403);
    }

    @Test(groups = {"security"})
    @Story("Akses anonim ke laporan ditolak")
    @TmsLink("API-SEC-004")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi request tanpa session cookie ditolak pada endpoint laporan.")
    public void anonymousCannotReadActivityReport() {
        Response response = anonymousProbe.get(ManagementEndpoints.USERS);

        assertStatusIn(response, 401, 403);
    }

    @Test(groups = {"security"})
    @Story("Akses anonim untuk menulis ditolak")
    @TmsLink("API-SEC-005")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi request tanpa session cookie tidak dapat membuat master data.")
    public void anonymousCannotCreateDivision() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", "AUTO_SIT_SECURITY_PROBE");

        Response response = anonymousProbe.postAnonymous(ManagementEndpoints.DIVISION, body);

        assertStatusIn(response, 401, 403);
    }

    @Test(groups = {"security"})
    @Story("Cookie tidak valid ditolak")
    @TmsLink("API-SEC-006")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi cookie session yang dimodifikasi tidak dapat dipakai untuk mengakses profil.")
    public void tamperedCookieIsRejected() {
        Response response = AuthClient.currentUserWithCookie("hadir_web_magang=Fe26.2*tampered*session*value");

        assertStatus(response, 401);
    }

    @Test(groups = {"security"})
    @Story("Presensi tanpa sesi ditolak")
    @TmsLink("API-SEC-007")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi endpoint presensi mandiri tidak dapat diakses tanpa sesi.")
    public void anonymousCannotReadLastActivity() {
        Response response = anonymousProbe.get(AttendanceEndpoints.LAST_ACTIVITY);

        assertStatusIn(response, 401, 403);
    }
}
