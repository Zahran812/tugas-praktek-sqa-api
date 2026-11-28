package com.dikahadir.api.tests.employee;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.clients.RequestClient;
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

import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPathNotNull;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;

/**
 * SIT API cases API-ESS-LMB-001 .. API-ESS-LMB-002 (overtime history).
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Pengajuan Lembur")
public class EmployeeOvertimeTest {

    private final RequestClient requestClient = new RequestClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"overtime"})
    @Story("Riwayat lembur pribadi")
    @TmsLink("API-ESS-LMB-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query riwayat dan status persetujuan pengajuan lembur pribadi karyawan.")
    public void overtimeHistory() {
        Response response = requestClient.overtimes(employeeId(), 0);

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "total");
        assertJsonPathNotNull(response, "data");
    }

    @Test(groups = {"overtime"})
    @Story("Pagination riwayat lembur")
    @TmsLink("API-ESS-LMB-002")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi pagination data riwayat lembur memakai parameter $skip.")
    public void overtimeHistorySecondPage() {
        Response response = requestClient.overtimes(employeeId(), 10);

        assertStatus(response, 200);
        assertJsonPath(response, "skip", 10);
        assertJsonPathNotNull(response, "data");
    }

    private String employeeId() {
        String userId = SessionManager.get(Role.EMPLOYEE_PKWT).userId();
        if (userId == null) {
            throw new SkipException("Employee user id is not available from the profile endpoint");
        }
        return userId;
    }
}
