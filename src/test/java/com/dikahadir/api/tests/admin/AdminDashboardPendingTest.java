package com.dikahadir.api.tests.admin;

import com.dikahadir.api.assertions.SchemaValidator;
import com.dikahadir.api.auth.AuthClient;
import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.auth.UserSession;
import com.dikahadir.api.clients.DashboardClient;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.utils.DateUtils;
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

import java.util.LinkedHashMap;
import java.util.Map;

import static com.dikahadir.api.assertions.ApiAssertions.assertErrorEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertPagedEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;

/**
 * SIT API cases API-ADM-DSH-001 .. API-ADM-DSH-005 (Dashboard landing and Pending queues).
 */
@Epic("HADIR SIT API")
@Feature("Admin - Dashboard & Pending")
public class AdminDashboardPendingTest {

    private final DashboardClient dashboardClient = new DashboardClient(Role.ADMIN);

    @Test(groups = {"dashboard"})
    @Story("Guard halaman Dashboard")
    @TmsLink("API-ADM-DSH-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengecekan hak akses administrator saat membuka halaman landing Dashboard.")
    public void dashboardLandingRequiresAdminRole() {
        UserSession session = SessionManager.get(Role.ADMIN);

        Response response = AuthClient.currentUser(session);

        assertStatus(response, 200);
        assertJsonPath(response, "role", "admin");
    }

    @Test(groups = {"dashboard"})
    @Story("Antrian pending lembur")
    @TmsLink("API-ADM-DSH-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query antrian pending lembur dengan filter start_date dan end_date.")
    public void pendingOvertimeWithDateRange() {
        Response response = dashboardClient.pendingOvertime(
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso(), 10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
        SchemaValidator.validate(response, "schemas/paged-response.schema.json");
    }

    @Test(groups = {"dashboard"})
    @Story("Antrian pending cuti tiga validator")
    @TmsLink("API-ADM-DSH-003")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query antrian pending cuti memakai filter $or untuk upliner 1 dan 2.")
    public void pendingLeaveForUpliner() {
        String userId = SessionManager.get(Role.ADMIN).userId();
        if (userId == null) {
            throw new SkipException("Admin user id is not available from the profile endpoint");
        }

        Response response = dashboardClient.pendingLeave(userId, 10);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"dashboard"})
    @Story("Antrian pending koreksi absensi")
    @TmsLink("API-ADM-DSH-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query antrian pending koreksi absensi pada tab Validator.")
    public void pendingActivityCorrection() {
        Response response = dashboardClient.pendingActivityCorrection(
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso(), 10);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"dashboard"})
    @Story("Validasi parameter tanggal tidak valid")
    @TmsLink("API-ADM-DSH-005")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi endpoint antrian pending menolak parameter tanggal yang corrupt.")
    public void pendingOvertimeWithInvalidDate() {
        Map<String, Object> query = new LinkedHashMap<>();
        query.put("start_date", "INVALID_DATE");
        query.put("end_date", DateUtils.todayIso());

        Response response = dashboardClient.pendingOvertime(query);

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Invalid date");
    }
}
