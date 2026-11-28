package com.dikahadir.api.tests.employee;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.clients.AttendanceClient;
import com.dikahadir.api.clients.RequestClient;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.utils.DateUtils;
import com.dikahadir.api.utils.IdExtractor;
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
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertPagedEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-CRK-001 .. API-ESS-CRK-004 (attendance correction).
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Koreksi Absensi")
public class EmployeeCorrectionTest {

    private final RequestClient requestClient = new RequestClient(Role.EMPLOYEE_PKWT);
    private final AttendanceClient attendanceClient = new AttendanceClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"correction", "mutation"})
    @Story("Pengajuan koreksi lengkap")
    @TmsLink("API-ESS-CRK-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengajuan koreksi presensi lengkap (jam masuk, jam keluar, zona waktu, WFH).")
    public void submitFullCorrection() {
        Response response = requestClient.activityCorrection(
                DateUtils.futureTimestamp(-2, 1, 0),
                DateUtils.futureTimestamp(-2, 10, 0),
                "+07:00",
                false);

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil melakukan Koreksi");
    }

    @Test(groups = {"correction", "mutation"})
    @Story("Koreksi untuk aktivitas tertentu")
    @TmsLink("API-ESS-CRK-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengajuan koreksi untuk aktivitas ID tertentu (lupa clock out). "
            + "ID aktivitas diambil dari riwayat presensi live.")
    public void submitCorrectionForSpecificActivity() {
        Response history = attendanceClient.activityHistory(employeeId(), 10, 0);
        assertStatus(history, 200);
        String activityId = IdExtractor.requireFirstId(history, "employee activity history");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("activity_id", activityId);
        body.put("date_out", DateUtils.futureTimestamp(-1, 10, 30));
        body.put("time_zone", "+07:00");

        Response response = requestClient.activityCorrection(body);

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil melakukan Koreksi");
    }

    @Test(groups = {"correction", "mutation"})
    @Story("Koreksi dengan kronologi tidak logis")
    @TmsLink("API-ESS-CRK-003")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan koreksi bila jam keluar lebih awal daripada jam masuk.")
    public void submitCorrectionWithInvalidChronology() {
        Response response = requestClient.activityCorrection(
                DateUtils.futureTimestamp(-2, 10, 0),
                DateUtils.futureTimestamp(-2, 1, 0),
                "+07:00",
                false);

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Jam keluar tidak boleh mendahului jam masuk");
    }

    @Test(groups = {"correction"})
    @Story("Riwayat koreksi pribadi")
    @TmsLink("API-ESS-CRK-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengambilan riwayat status permohonan koreksi presensi pribadi.")
    public void correctionHistory() {
        Response response = requestClient.corrections(employeeId(), 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    private String employeeId() {
        String userId = SessionManager.get(Role.EMPLOYEE_PKWT).userId();
        if (userId == null) {
            throw new SkipException("Employee user id is not available from the profile endpoint");
        }
        return userId;
    }
}
