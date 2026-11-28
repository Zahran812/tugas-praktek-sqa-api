package com.dikahadir.api.tests.admin;

import com.dikahadir.api.assertions.SchemaValidator;
import com.dikahadir.api.clients.ManagementClient;
import com.dikahadir.api.constants.Role;
import com.dikahadir.api.utils.DateUtils;
import com.dikahadir.api.utils.IdExtractor;
import com.dikahadir.api.utils.TestDataFactory;
import io.qameta.allure.Allure;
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

import java.util.List;

import static com.dikahadir.api.assertions.ApiAssertions.assertBinaryPayload;
import static com.dikahadir.api.assertions.ApiAssertions.assertJsonPathNotNull;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertPagedEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * SIT API cases API-ADM-MGT-001 .. API-ADM-MGT-012 (management / master data).
 */
@Epic("HADIR SIT API")
@Feature("Admin - Management")
public class AdminManagementTest {

    private final ManagementClient managementClient = new ManagementClient(Role.ADMIN);

    @Test(groups = {"management"})
    @Story("Daftar pengguna")
    @TmsLink("API-ADM-MGT-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi daftar pengguna karyawan dengan pagination dan sorting createdAt.")
    public void userList() {
        Response response = managementClient.users(20, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"management"})
    @Story("Daftar pengguna tanpa operator sort")
    @TmsLink("API-ADM-MGT-001-LIVE")
    @Severity(SeverityLevel.MINOR)
    @Description("Test pembanding: memverifikasi endpoint /api/users tanpa operator $sort, untuk "
            + "membuktikan bahwa kegagalan 500 berasal dari parameter sorting, bukan dari endpoint.")
    public void userListWithoutSortOperator() {
        Response response = managementClient.usersWithoutSort(20, 0);

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"management"})
    @Story("Export pengguna")
    @TmsLink("API-ADM-MGT-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi export data pengguna mengembalikan payload spreadsheet.")
    public void exportUsers() {
        Response response = managementClient.exportUsers(true);

        assertStatus(response, 200);
        assertBinaryPayload(response);
    }

    @Test(groups = {"management"})
    @Story("Hapus pengguna tidak dikenal")
    @TmsLink("API-ADM-MGT-003")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Dokumen SIT memakai ID placeholder 'usr-test-delete'. Karena tidak ada endpoint pembuatan "
            + "user yang terdokumentasi, kontrak yang dapat diverifikasi secara aman adalah penolakan ID "
            + "tidak dikenal, bukan penghapusan user nyata milik environment.")
    public void deleteUnknownUserIsRejected() {
        Response response = managementClient.deleteUser("usr-test-delete");

        Allure.step("Verify unknown user id is not deleted with 2xx", () ->
                assertThat(response.statusCode())
                        .as("Non-existent user must not be deleted successfully (body: %s)",
                                response.getBody().asString())
                        .isGreaterThanOrEqualTo(300));
    }

    @Test(groups = {"management"})
    @Story("Daftar divisi")
    @TmsLink("API-ADM-MGT-004")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi master divisi. Dokumen SIT mengharapkan envelope {total, data}.")
    public void divisionList() {
        Response response = managementClient.divisions();

        assertStatus(response, 200);
        assertJsonPathNotNull(response, "total");
        assertJsonPathNotNull(response, "data");
    }

    @Test(groups = {"mutation", "management"}, priority = 1)
    @Story("Tambah divisi")
    @TmsLink("API-ADM-MGT-005")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penambahan divisi baru dengan nama berprefix AUTO_SIT_ agar mudah ditelusuri.")
    public void createDivision() {
        String name = TestDataFactory.divisionName();

        Response response = managementClient.createDivision(name);

        assertStatus(response, 201);
        assertSuccessTrue(response);
        assertMessageContains(response, "Divisi");
    }

    @Test(groups = {"management"})
    @Story("Daftar departemen")
    @TmsLink("API-ADM-MGT-006")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi daftar unit kerja / departemen perusahaan.")
    public void departmentList() {
        Response response = managementClient.departments();

        assertStatus(response, 200);
        assertPagedEnvelope(response);
        SchemaValidator.validate(response, "schemas/paged-response.schema.json");
    }

    @Test(groups = {"management"})
    @Story("Daftar posisi")
    @TmsLink("API-ADM-MGT-007")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi daftar posisi / job role karyawan.")
    public void positionList() {
        Response response = managementClient.positions();

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"management"})
    @Story("Daftar absen point")
    @TmsLink("API-ADM-MGT-008")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Memverifikasi daftar titik koordinat absen beserta radius geofencing.")
    public void locationList() {
        Response response = managementClient.locations();

        assertStatus(response, 200);
        assertPagedEnvelope(response);
    }

    @Test(groups = {"mutation", "management"}, priority = 2)
    @Story("Tambah jadwal kerja")
    @TmsLink("API-ADM-MGT-009")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penambahan jadwal kerja baru bertipe REGULAR dengan hari kerja Senin-Jumat.")
    public void createSchedule() {
        Response response = managementClient.createSchedule(
                TestDataFactory.scheduleName(),
                "REGULAR",
                DateUtils.daysAheadIso(3),
                List.of("MON", "TUE", "WED", "THU", "FRI"));

        assertStatus(response, 201);
        assertSuccessTrue(response);
    }

    @Test(groups = {"mutation", "management"}, priority = 3)
    @Story("Hapus jadwal kerja")
    @TmsLink("API-ADM-MGT-010")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penghapusan jadwal kerja berdasarkan ID. Test membuat jadwal sendiri lalu "
            + "menghapusnya sehingga tidak menyentuh data milik environment.")
    public void deleteOwnSchedule() {
        Response created = managementClient.createSchedule(
                TestDataFactory.scheduleName(),
                "REGULAR",
                DateUtils.daysAheadIso(5),
                List.of("MON", "TUE", "WED", "THU", "FRI"));
        assertStatus(created, 201);

        String scheduleId = IdExtractor.firstId(created);
        if (scheduleId == null) {
            throw new SkipException("Create schedule did not return an id, deletion cannot be chained");
        }

        Response response = managementClient.deleteSchedule(scheduleId);

        assertStatus(response, 200);
        assertSuccessTrue(response);
    }

    @Test(groups = {"mutation", "management"}, priority = 4)
    @Story("Tambah aturan cuti unit")
    @TmsLink("API-ADM-MGT-011")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pembuatan aturan alokasi dan kuota cuti untuk unit kerja tertentu.")
    public void createUnitLeaveRule() {
        Response response = managementClient.createUnitLeaveRule("unit-10", 12, 5);

        assertStatus(response, 201);
        assertSuccessTrue(response);
        assertMessageContains(response, "Aturan Cuti");
    }

    @Test(groups = {"mutation", "management"}, priority = 5)
    @Story("Hapus aturan cuti unit")
    @TmsLink("API-ADM-MGT-012")
    @Severity(SeverityLevel.MINOR)
    @Description("Memverifikasi penghapusan detail aturan cuti unit. Test membuat aturan sendiri lalu "
            + "menghapusnya bila API mengembalikan ID.")
    public void deleteOwnUnitLeaveRule() {
        Response created = managementClient.createUnitLeaveRule("unit-10", 10, 3);

        String ruleId = IdExtractor.firstId(created);
        if (ruleId == null) {
            throw new SkipException("Create unit leave rule did not return an id, deletion cannot be chained");
        }

        Response response = managementClient.deleteUnitLeaveRule(ruleId);

        assertStatus(response, 200);
        assertSuccessTrue(response);
    }
}
