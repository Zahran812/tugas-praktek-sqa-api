package com.dikahadir.api.tests.employee;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.clients.RequestClient;
import com.dikahadir.api.constants.Role;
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

import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertPagedEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-CUT-001 .. API-ESS-CUT-002 (leave requests).
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Pengajuan Cuti")
public class EmployeeLeaveTest {

    private final RequestClient requestClient = new RequestClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"leave"})
    @Story("Riwayat dan status cuti")
    @TmsLink("API-ESS-CUT-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query riwayat dan status persetujuan pengajuan cuti pribadi karyawan.")
    public void leaveHistory() {
        Response response = requestClient.leaves(employeeId(), 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"leave", "mutation"})
    @Story("Pembatalan pengajuan cuti")
    @TmsLink("API-ESS-CUT-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pembatalan pengajuan cuti yang masih pending. ID cuti diambil dari data live.")
    public void cancelPendingLeave() {
        Response history = requestClient.leaves(employeeId(), 0);
        assertStatus(history, 200);
        String leaveId = IdExtractor.requireFirstId(history, "employee leave request");

        Response response = requestClient.cancelLeave(leaveId, "Pembatalan rencana dinas pribadi");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Pengajuan cuti berhasil dibatalkan");
    }

    private String employeeId() {
        String userId = SessionManager.get(Role.EMPLOYEE_PKWT).userId();
        if (userId == null) {
            throw new SkipException("Employee user id is not available from the profile endpoint");
        }
        return userId;
    }
}
