package com.dikahadir.api.tests.admin;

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
import org.testng.annotations.Test;

import static com.dikahadir.api.assertions.ApiAssertions.assertErrorEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertHeaderPresent;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPathNotNull;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ADM-AUT-001 .. API-ADM-AUT-006.
 */
@Epic("HADIR SIT API")
@Feature("Admin - Autentikasi")
public class AdminAuthTest {

    @Test(groups = {"auth"})
    @Story("Login administrator dengan kredensial valid")
    @TmsLink("API-ADM-AUT-001")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi login administrator dengan email valid dan password terenkripsi RSA-OAEP "
            + "mengembalikan 200 OK, role admin dan session cookie.")
    public void adminLoginWithValidCredentials() {
        String email = ConfigManager.require(Role.ADMIN.emailKey());
        String encPass = RsaPasswordEncryptor.encrypt(ConfigManager.require(Role.ADMIN.passwordKey()));

        Response response = AuthClient.loginRaw(email, encPass, "local");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertJsonPath(response, "message", "Berhasil login");
        assertJsonPath(response, "role", "admin");
        assertHeaderPresent(response, "Set-Cookie");
        SchemaValidator.validate(response, "schemas/login-success.schema.json");
    }

    @Test(groups = {"auth"})
    @Story("Login administrator dengan password salah")
    @TmsLink("API-ADM-AUT-002")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan login administrator saat password salah. Dokumen SIT "
            + "mengharapkan 401 NotAuthenticated dengan pesan 'Email atau password salah'.")
    public void adminLoginWithWrongPassword() {
        String email = ConfigManager.require(Role.ADMIN.emailKey());
        String encPass = RsaPasswordEncryptor.encrypt("WrongPassword!2026");

        Response response = AuthClient.loginRaw(email, encPass, "local");

        assertStatus(response, 401);
        assertErrorEnvelope(response, "NotAuthenticated", 401);
        assertMessageContains(response, "Email atau password salah");
        SchemaValidator.validate(response, "schemas/error.schema.json");
    }

    @Test(groups = {"auth"})
    @Story("Login administrator tanpa kredensial")
    @TmsLink("API-ADM-AUT-003")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi respon sistem saat login admin tanpa body email atau password. "
            + "Dokumen SIT mengharapkan 400 BadRequest 'Missing credentials'.")
    public void adminLoginWithoutCredentials() {
        Response response = AuthClient.loginRawBody("{\"strategy\":\"local\"}");

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Missing credentials");
    }

    @Test(groups = {"auth"})
    @Story("Profil administrator dengan session valid")
    @TmsLink("API-ADM-AUT-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi GET /api/user dengan cookie session mengembalikan profil administrator aktif.")
    public void adminProfileWithValidSession() {
        UserSession session = SessionManager.get(Role.ADMIN);

        Response response = AuthClient.currentUser(session);

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "id");
        assertJsonPath(response, "fullname", "Admin Hadir");
        assertJsonPath(response, "role", "admin");
        SchemaValidator.validate(response, "schemas/user-profile.schema.json");
    }

    @Test(groups = {"auth"})
    @Story("Profil administrator tanpa session")
    @TmsLink("API-ADM-AUT-005")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi akses /api/user tanpa cookie session ditolak dengan 401 Unauthorized.")
    public void adminProfileWithoutSession() {
        Response response = AuthClient.currentUserAnonymous();

        assertStatus(response, 401);
        assertErrorEnvelope(response, "NotAuthenticated", 401);
        SchemaValidator.validate(response, "schemas/error.schema.json");
    }

    @Test(groups = {"auth"})
    @Story("Logout administrator")
    @TmsLink("API-ADM-AUT-006")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi logout memutus sesi dan cookie yang sama tidak dapat dipakai lagi. "
            + "Skenario memakai sesi khusus agar sesi bersama tidak terganggu.")
    public void adminLogoutInvalidatesSession() {
        UserSession dedicatedSession = AuthClient.login(Role.ADMIN);

        Response logout = AuthClient.logout(dedicatedSession);
        assertStatus(logout, 200);
        assertSuccessTrue(logout);
        assertJsonPath(logout, "message", "Berhasil logout");

        Response afterLogout = AuthClient.currentUser(dedicatedSession);
        assertStatus(afterLogout, 401);
    }
}
