package com.dikahadir.api.tests.admin;

import com.dikahadir.api.auth.SessionManager;
import com.dikahadir.api.clients.ApprovalClient;
import com.dikahadir.api.clients.DashboardClient;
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

import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ADM-APP-001 .. API-ADM-APP-006 (approval actions).
 *
 * <p>Every scenario resolves a real record id from the live pending queue, because the SIT
 * document only contains placeholder ids. When the environment has no eligible pending
 * record the scenario is skipped instead of asserting on fabricated data.</p>
 */
@Epic("HADIR SIT API")
@Feature("Admin - Approval Tindakan")
public class AdminApprovalTest {

    private final ApprovalClient approvalClient = new ApprovalClient(Role.ADMIN);
    private final DashboardClient dashboardClient = new DashboardClient(Role.ADMIN);
    private final RequestClient employeeRequests = new RequestClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"mutation", "approval"}, priority = 1)
    @Story("Setujui permohonan lembur")
    @TmsLink("API-ADM-APP-001")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi eksekusi approval permohonan lembur pada antrian pending validator lembur.")
    public void approveOvertimeRequest() {
        Response pending = dashboardClient.pendingOvertime(
                DateUtils.daysAgoIso(60), DateUtils.todayIso(), 10, 0);
        assertStatus(pending, 200);
        String overtimeId = IdExtractor.requireFirstId(pending, "pending overtime request");

        Response response = approvalClient.decideOvertime(overtimeId, true, null);

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil menyetujui permintaan lembur");
    }

    @Test(groups = {"mutation", "approval"}, priority = 2)
    @Story("Tolak permohonan lembur")
    @TmsLink("API-ADM-APP-002")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan lembur dengan menyertakan alasan reject_notes.")
    public void rejectOvertimeRequest() {
        Response pending = dashboardClient.pendingOvertime(
                DateUtils.daysAgoIso(60), DateUtils.todayIso(), 10, 0);
        assertStatus(pending, 200);
        String overtimeId = IdExtractor.idAt(pending, 1);
        if (overtimeId == null) {
            throw new SkipException("No second pending overtime request available to reject");
        }

        Response response = approvalClient.decideOvertime(overtimeId, false,
                "Tugas lembur tidak sesuai dengan deskripsi pekerjaan");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil menolak permintaan lembur");
    }

    @Test(groups = {"mutation", "approval"}, priority = 3)
    @Story("Setujui permohonan cuti")
    @TmsLink("API-ADM-APP-003")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi persetujuan pengajuan cuti karyawan oleh atasan/admin.")
    public void approveLeaveRequest() {
        Response pending = dashboardClient.pendingLeave(
                SessionManager.get(Role.ADMIN).userId(), 10);
        assertStatus(pending, 200);
        String leaveId = IdExtractor.requireFirstId(pending, "pending leave request");

        Response response = approvalClient.decideLeave(leaveId, true, null);

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil menyetujui permintaan cuti");
    }

    @Test(groups = {"mutation", "approval"}, priority = 4)
    @Story("Tolak permohonan cuti")
    @TmsLink("API-ADM-APP-004")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan pengajuan cuti disertai catatan penolakan.")
    public void rejectLeaveRequest() {
        Response pending = dashboardClient.pendingLeave(
                SessionManager.get(Role.ADMIN).userId(), 10);
        assertStatus(pending, 200);
        String leaveId = IdExtractor.idAt(pending, 1);
        if (leaveId == null) {
            throw new SkipException("No second pending leave request available to reject");
        }

        Response response = approvalClient.decideLeave(leaveId, false,
                "Kuota cuti pada periode ini sudah penuh");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil menolak permintaan cuti");
    }

    @Test(groups = {"mutation", "approval"}, priority = 5)
    @Story("Setujui koreksi absensi")
    @TmsLink("API-ADM-APP-005")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi persetujuan koreksi absensi. Karyawan membuat pengajuan koreksi lebih dulu "
            + "(API chaining) sehingga data yang diubah adalah data uji milik sendiri.")
    public void approveActivityCorrection() {
        String correctionId = createOwnCorrectionAndResolveId();

        Response response = approvalClient.decideActivityCorrection(
                correctionId, true, null, SessionManager.get(Role.ADMIN).userId());

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil menyetujui koreksi absen");
    }

    @Test(groups = {"mutation", "approval"}, priority = 6)
    @Story("Tolak koreksi absensi")
    @TmsLink("API-ADM-APP-006")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penolakan koreksi absensi dengan alasan validasi, memakai pengajuan uji "
            + "yang dibuat oleh karyawan uji.")
    public void rejectActivityCorrection() {
        String correctionId = createOwnCorrectionAndResolveId();

        Response response = approvalClient.decideActivityCorrection(
                correctionId, false,
                "Bukti tidak valid atau jam koreksi tidak sesuai log CCTV",
                SessionManager.get(Role.ADMIN).userId());

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil menolak permintaan koreksi absen");
    }

    private String createOwnCorrectionAndResolveId() {
        Response created = employeeRequests.activityCorrection(
                DateUtils.futureTimestamp(-1, 1, 0),
                DateUtils.futureTimestamp(-1, 10, 0),
                "+07:00",
                false);
        assertStatus(created, 200);

        Response pending = dashboardClient.pendingActivityCorrectionLive(
                DateUtils.daysAgoIso(60), DateUtils.todayIso(), 10);
        assertStatus(pending, 200);
        return IdExtractor.requireFirstId(pending, "pending activity correction created by the test employee");
    }
}
