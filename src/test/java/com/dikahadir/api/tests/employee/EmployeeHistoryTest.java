package com.dikahadir.api.tests.employee;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.clients.AttendanceClient;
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

import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertPagedEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-HIS-001 .. API-ESS-HIS-003 (attendance history).
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Riwayat Presensi")
public class EmployeeHistoryTest {

    private final AttendanceClient attendanceClient = new AttendanceClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"history"})
    @Story("Ringkasan presensi bulanan")
    @TmsLink("API-ESS-HIS-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi ringkasan presensi bulanan untuk widget dashboard profil karyawan.")
    public void monthlySummary() {
        Response response = attendanceClient.summary(
                DateUtils.currentMonthNumber(), DateUtils.currentYear());

        assertStatus(response, 200);
        assertSuccessTrue(response);
    }

    @Test(groups = {"history"})
    @Story("Riwayat absensi pribadi")
    @TmsLink("API-ESS-HIS-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query riwayat absensi harian pribadi karyawan pada halaman history.")
    public void personalActivityHistory() {
        Response response = attendanceClient.activityHistory(employeeId(), 10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"history"})
    @Story("Pagination riwayat absensi")
    @TmsLink("API-ESS-HIS-003")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi mekanisme pagination riwayat absensi memakai parameter $skip.")
    public void personalActivityHistorySecondPage() {
        Response response = attendanceClient.activityHistory(employeeId(), 10, 10);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
        assertJsonPath(response, "skip", 10);
    }

    private String employeeId() {
        String userId = SessionManager.get(Role.EMPLOYEE_PKWT).userId();
        if (userId == null) {
            throw new SkipException("Employee user id is not available from the profile endpoint");
        }
        return userId;
    }
}
