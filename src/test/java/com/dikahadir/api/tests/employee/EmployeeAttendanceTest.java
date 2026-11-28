package com.dikahadir.api.tests.employee;

import com.dikahadir.api.clients.AttendanceClient;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.utils.DateUtils;
import com.dikahadir.api.utils.TestDataFactory;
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
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPath;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPathNotNull;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-ATT-001 .. API-ESS-ATT-006.
 *
 * <p>Attendance is a state machine: the negative out-of-order case must run before the
 * account clocks in, therefore explicit priorities are used.</p>
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Presensi Mandiri")
public class EmployeeAttendanceTest {

    private final AttendanceClient attendanceClient = new AttendanceClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"attendance", "mutation"}, priority = 1)
    @Story("Clock out sebelum clock in")
    @TmsLink("API-ESS-ATT-006")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan absen keluar bila karyawan belum melakukan absen masuk hari ini. "
            + "Skenario dilewati jika akun uji sudah memiliki aktivitas hari ini.")
    public void clockOutBeforeClockInIsRejected() {
        if (!hasNoActivityToday()) {
            throw new SkipException("Test account already has attendance activity today, "
                    + "the out-of-order clock out scenario cannot be verified");
        }

        Response response = attendanceClient.clockOut(
                "Langsung pulang", DateUtils.utcTimestamp(0));

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Tidak dapat melakukan absen keluar sebelum melakukan absen masuk");
    }

    @Test(groups = {"attendance", "mutation"}, priority = 2)
    @Story("Clock in di luar radius kantor")
    @TmsLink("API-ESS-ATT-003")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi penolakan clock in saat koordinat berada di luar radius absen point "
            + "(Bandung, jauh dari kantor Jakarta).")
    public void clockInOutsideGeofenceIsRejected() {
        Response response = attendanceClient.clockIn(
                "-6.917464", "107.619123", TestDataFactory.selfieDataUri(), "+07:00");

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "radius");
    }

    @Test(groups = {"attendance", "mutation"}, priority = 3)
    @Story("Clock in tanpa foto")
    @TmsLink("API-ESS-ATT-004")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penolakan clock in saat foto bukti kehadiran tidak disertakan.")
    public void clockInWithoutPhotoIsRejected() {
        Response response = attendanceClient.clockIn(
                "-6.208800", "106.845600", null, "+07:00");

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Foto presensi wajib disertakan");
    }

    @Test(groups = {"attendance", "mutation"}, priority = 4)
    @Story("Clock in valid")
    @TmsLink("API-ESS-ATT-002")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi pengiriman presensi masuk dengan koordinat GPS valid dan foto selfie.")
    public void clockInWithValidPayload() {
        if (!hasNoActivityToday()) {
            throw new SkipException("Test account already clocked in today");
        }

        Response response = attendanceClient.clockIn(
                "-6.208800", "106.845600", TestDataFactory.selfieDataUri(), "+07:00");

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil Absen Masuk");
    }

    @Test(groups = {"attendance", "mutation"}, priority = 5)
    @Story("Clock out valid")
    @TmsLink("API-ESS-ATT-005")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi pengiriman presensi keluar dengan catatan harian dan stempel waktu.")
    public void clockOutWithValidPayload() {
        if (hasNoActivityToday()) {
            throw new SkipException("Test account has not clocked in today, clock out cannot be verified");
        }

        Response response = attendanceClient.clockOut(
                "Selesai menyelesaikan seluruh tugas harian", DateUtils.utcTimestamp(0));

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Berhasil Absen Keluar");
    }

    @Test(groups = {"attendance"}, priority = 6)
    @Story("Status presensi terakhir")
    @TmsLink("API-ESS-ATT-001")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi pengecekan status presensi terakhir untuk menentukan tombol aktif "
            + "Absen Masuk atau Absen Keluar.")
    public void lastActivityStatus() {
        Response response = attendanceClient.lastActivity();

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "is_no_activity");
        assertJsonPathNotNull(response, "status");
    }

    private boolean hasNoActivityToday() {
        Response last = attendanceClient.lastActivity();
        assertStatus(last, 200);
        return Boolean.TRUE.equals(last.jsonPath().getBoolean("is_no_activity"));
    }
}
