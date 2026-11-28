package com.dikahadir.api.tests.employee;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.clients.RequestClient;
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

import static com.dikahadir.api.assertions.ApiAssertions.assertErrorEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-REQ-001 .. API-ESS-REQ-004 (employee permit requests).
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Pengajuan Izin")
public class EmployeePermitTest {

    private final RequestClient requestClient = new RequestClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"permit", "mutation"})
    @Story("Pengajuan izin terlambat")
    @TmsLink("API-ESS-REQ-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengajuan izin terlambat dengan estimasi jam tiba dan alasan keterlambatan.")
    public void submitLatePermit() {
        Response response = requestClient.latePermit(
                employeeId(),
                DateUtils.futureTimestamp(1, 2, 30),
                "Kendala teknis kendaraan di perjalanan",
                "+07:00");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil mengajukan izin terlambat");
    }

    @Test(groups = {"permit", "mutation"})
    @Story("Izin terlambat tanpa alasan")
    @TmsLink("API-ESS-REQ-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penolakan pengajuan izin terlambat tanpa alasan keterlambatan.")
    public void submitLatePermitWithoutReason() {
        Response response = requestClient.latePermit(
                employeeId(),
                DateUtils.futureTimestamp(1, 2, 30),
                "",
                "+07:00");

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Alasan izin terlambat wajib diisi");
    }

    @Test(groups = {"permit", "mutation"})
    @Story("Pengajuan izin pulang cepat")
    @TmsLink("API-ESS-REQ-003")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengajuan izin pulang cepat dengan jam keluar dan alasan kepulangan.")
    public void submitEarlyPermit() {
        Response response = requestClient.earlyPermit(
                employeeId(),
                DateUtils.futureTimestamp(1, 8, 0),
                "Menghadiri agenda keluarga mendesak",
                "+07:00");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil mengajukan pulang cepat");
    }

    @Test(groups = {"permit", "mutation"})
    @Story("Pengajuan izin off")
    @TmsLink("API-ESS-REQ-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengajuan izin off libur shift mandiri oleh karyawan.")
    public void submitOffPermit() {
        Response response = requestClient.offPermit(
                DateUtils.futureTimestamp(7, 7, 0),
                "Mengganti jadwal dinas malam");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil melakukan request izin off");
    }

    private String employeeId() {
        String userId = SessionManager.get(Role.EMPLOYEE_PKWT).userId();
        if (userId == null) {
            throw new SkipException("Employee user id is not available from the profile endpoint");
        }
        return userId;
    }
}
