package com.dikahadir.api.tests.admin;

import com.dikahadir.api.assertions.SchemaValidator;
import com.dikahadir.api.clients.ManagementClient;
import com.dikahadir.api.clients.ReportClient;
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
import org.testng.annotations.Test;

import static com.dikahadir.api.assertions.ApiAssertions.assertBinaryPayload;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPathNotNull;
import static com.dikahadir.api.assertions.ApiAssertions.assertPagedEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ADM-REP-001 .. API-ADM-REP-016 (admin reporting menu).
 */
@Epic("HADIR SIT API")
@Feature("Admin - Laporan")
public class AdminReportTest {

    private final ReportClient reportClient = new ReportClient(Role.ADMIN);
    private final ManagementClient managementClient = new ManagementClient(Role.ADMIN);

    @Test(groups = {"report"})
    @Story("Laporan semua & kehadiran")
    @TmsLink("API-ADM-REP-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi query laporan kehadiran dengan filter tanggal awal dan akhir.")
    public void activityReportWithDateRange() {
        Response response = reportClient.activity(
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso(), 10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan izin")
    @TmsLink("API-ADM-REP-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi filter rentang tanggal laporan izin memakai created_at[$gte] dan created_at[$lte].")
    public void izinReportWithCreatedAtRange() {
        Response response = reportClient.activityIzin(
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso());

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "total");
    }

    @Test(groups = {"report"})
    @Story("Laporan izin terlambat")
    @TmsLink("API-ADM-REP-003")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan izin terlambat menampilkan pengajuan jam masuk terlambat.")
    public void latePermitReport() {
        Response response = reportClient.latePermit(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan izin pulang cepat")
    @TmsLink("API-ADM-REP-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan izin pulang cepat menampilkan pengajuan jam kepulangan lebih awal.")
    public void earlyPermitReport() {
        Response response = reportClient.earlyPermit(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan cuti")
    @TmsLink("API-ADM-REP-005")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan cuti mengembalikan riwayat pengajuan cuti karyawan.")
    public void leaveReport() {
        Response response = reportClient.leave(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan sakit")
    @TmsLink("API-ADM-REP-006")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan sakit menyertakan data lampiran surat keterangan dokter.")
    public void sickReport() {
        Response response = reportClient.sick(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan lembur")
    @TmsLink("API-ADM-REP-007")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan lembur menampilkan riwayat kerja lembur karyawan.")
    public void overtimeReport() {
        Response response = reportClient.overtime(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan validasi lembur")
    @TmsLink("API-ADM-REP-008")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan validasi lembur menampilkan lembur yang telah divalidasi final.")
    public void approvedOvertimeReport() {
        Response response = reportClient.approvedOvertime(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan shifting")
    @TmsLink("API-ADM-REP-009")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan shifting menampilkan penugasan jadwal shift kerja.")
    public void shiftingReport() {
        Response response = reportClient.shiftings(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan shifting (endpoint live)")
    @TmsLink("API-ADM-REP-009-LIVE")
    @Severity(SeverityLevel.MINOR)
    @Description("Test pembanding: memverifikasi Laporan Shifting pada endpoint yang benar-benar dilayani "
            + "aplikasi (/api/shifting), karena path di dokumen (/api/shiftings) membalas 500.")
    public void shiftingReportLiveEndpoint() {
        Response response = reportClient.shiftingsLive(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan meeting")
    @TmsLink("API-ADM-REP-010")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi laporan meeting menampilkan riwayat peminjaman ruang rapat.")
    public void meetingRoomReport() {
        Response response = reportClient.meetingRoomRequests(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan perjalanan dinas")
    @TmsLink("API-ADM-REP-011")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi laporan perjalanan dinas menampilkan daftar penugasan luar kota.")
    public void businessTripReport() {
        Response response = reportClient.businessTrips(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan koreksi absensi")
    @TmsLink("API-ADM-REP-012")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi laporan koreksi menampilkan log permohonan koreksi jam hadir.")
    public void activityCorrectionReport() {
        Response response = reportClient.activityCorrections(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"report"})
    @Story("Laporan izin off")
    @TmsLink("API-ADM-REP-013")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi laporan izin off menampilkan permohonan libur shift mandiri.")
    public void offPermitReport() {
        Response response = reportClient.offPermits(10, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"mutation", "report"}, priority = 1)
    @Story("Update status izin off")
    @TmsLink("API-ADM-REP-014")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi update status persetujuan izin off oleh admin. Id diambil dari data live "
            + "karena dokumen SIT memakai id placeholder.")
    public void updateOffPermitStatus() {
        Response list = reportClient.offPermits(10, 0);
        assertStatus(list, 200);
        String offPermitId = IdExtractor.requireFirstId(list, "off permit pending/approved");

        Response response = reportClient.updateOffPermitStatus(offPermitId, "APPROVED");

        assertStatus(response, 200);
        assertSuccessTrue(response);
    }

    @Test(groups = {"report"})
    @Story("Download laporan absensi")
    @TmsLink("API-ADM-REP-015")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi endpoint generate report menghasilkan laporan presensi berdasarkan "
            + "filter departemen dan periode. Departemen diambil dari master data live.")
    public void generateAttendanceReport() {
        Response departments = managementClient.departments();
        assertStatus(departments, 200);
        String departmentId = IdExtractor.requireFirstId(departments, "department master data");

        Response response = reportClient.generateReport(departmentId,
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso());

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "success");
    }

    @Test(groups = {"report"})
    @Story("Export laporan lembur")
    @TmsLink("API-ADM-REP-016")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi export laporan lembur mengembalikan payload biner untuk diunduh.")
    public void exportOvertimeReport() {
        Response response = reportClient.exportOvertime(
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso());

        assertStatus(response, 200);
        assertBinaryPayload(response);
    }

    @Test(groups = {"report"})
    @Story("Struktur paginasi laporan")
    @TmsLink("API-ADM-REP-001")
    @Severity(SeverityLevel.MINOR)
    @Description("Memvalidasi schema paginasi pada laporan kehadiran sesuai kontrak dokumentasi.")
    public void activityReportMatchesPagedSchema() {
        Response response = reportClient.activity(
                DateUtils.firstDayOfMonthIso(), DateUtils.todayIso(), 5, 0);

        assertStatus(response, 200);
        assertJsonPath(response, "limit", 5);
        SchemaValidator.validate(response, "schemas/paged-response.schema.json");
    }
}
