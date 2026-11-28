package com.dikahadir.api.tests.employee;

import com.dikahadir.api.assertions.SchemaValidator;
import com.dikahadir.api.auth.AuthClient;
import com.dikahadir.api.auth.RsaPasswordEncryptor;
import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.auth.UserSession;
import com.dikahadir.api.config.ConfigManager;
import com.dikahadir.api.constants.Role;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import io.restassured.response.Response;
import org.testng.SkipException;
import org.testng.annotations.Test;

import static com.dikahadir.api.assertions.ApiAssertions.assertErrorEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertHeaderPresent;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPathNotNull;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-AUT-001 .. API-ESS-AUT-005.
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Autentikasi")
public class EmployeeAuthTest {

    @Test(groups = {"auth"})
    @Story("Login karyawan dengan kredensial valid")
    @TmsLink("API-ESS-AUT-001")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi login portal presensi mandiri dengan email dan password valid. "
            + "Dokumen SIT mengharapkan role 'karyawan' pada response.")
    public void employeeLoginWithValidCredentials() {
        String email = ConfigManager.require(Role.EMPLOYEE_PKWT.emailKey());
        String encPass = RsaPasswordEncryptor.encrypt(ConfigManager.require(Role.EMPLOYEE_PKWT.passwordKey()));

        Response response = AuthClient.loginRaw(email, encPass, "local");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertJsonPath(response, "message", "Berhasil login");
        assertJsonPath(response, "role", "karyawan");
        assertHeaderPresent(response, "Set-Cookie");
        SchemaValidator.validate(response, "schemas/login-success.schema.json");
    }

    @Test(groups = {"auth"})
    @Story("Login karyawan dengan password salah")
    @TmsLink("API-ESS-AUT-002")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan login karyawan saat password salah dengan pesan kesalahan standar.")
    public void employeeLoginWithWrongPassword() {
        String email = ConfigManager.require(Role.EMPLOYEE_PKWT.emailKey());
        String encPass = RsaPasswordEncryptor.encrypt("WrongPassword!2026");

        Response response = AuthClient.loginRaw(email, encPass, "local");

        assertStatus(response, 401);
        assertErrorEnvelope(response, "NotAuthenticated", 401);
        assertMessageContains(response, "Email atau password salah");
    }

    @Test(groups = {"auth"})
    @Story("Login karyawan dengan akun nonaktif")
    @TmsLink("API-ESS-AUT-003")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi akun karyawan berstatus nonaktif ditolak dengan 403 Forbidden. "
            + "Skenario memerlukan akun nonaktif khusus yang tidak tersedia pada konfigurasi lingkungan.")
    public void employeeLoginWithInactiveAccount() {
        if (!ConfigManager.hasCredential("inactive")) {
            throw new SkipException("No inactive employee account configured "
                    + "(set auth.inactive.email / auth.inactive.password to enable this case)");
        }
        String email = ConfigManager.require("auth.inactive.email");
        String encPass = RsaPasswordEncryptor.encrypt(ConfigManager.require("auth.inactive.password"));

        Response response = AuthClient.loginRaw(email, encPass, "local");

        assertStatus(response, 403);
        assertErrorEnvelope(response, "Forbidden", 403);
        assertMessageContains(response, "tidak aktif");
    }

    @Test(groups = {"auth"})
    @Story("Profil karyawan aktif")
    @TmsLink("API-ESS-AUT-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengambilan profil karyawan yang sedang login di portal mandiri.")
    public void employeeProfileWithValidSession() {
        UserSession session = SessionManager.get(Role.EMPLOYEE_PKWT);

        Response response = AuthClient.currentUser(session);

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "id");
        assertJsonPathNotNull(response, "fullname");
        SchemaValidator.validate(response, "schemas/user-profile.schema.json");
    }

    @Test(groups = {"auth"})
    @Story("Logout karyawan")
    @TmsLink("API-ESS-AUT-005")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi logout karyawan memutus sesi otentikasi.")
    public void employeeLogoutInvalidatesSession() {
        UserSession dedicatedSession = AuthClient.login(Role.EMPLOYEE_PKWT);

        Response logout = AuthClient.logout(dedicatedSession);
        assertStatus(logout, 200);
        assertSuccessTrue(logout);
        assertJsonPath(logout, "message", "Berhasil logout");

        Response afterLogout = AuthClient.currentUser(dedicatedSession);
        assertStatus(afterLogout, 401);
    }
}
