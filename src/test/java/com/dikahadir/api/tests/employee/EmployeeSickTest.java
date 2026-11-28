package com.dikahadir.api.tests.employee;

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
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.dikahadir.api.assertions.ApiAssertions.assertErrorEnvelope;
import static com.dikahadir.api.assertions.ApiAssertions.assertMessageContains;
import static com.dikahadir.api.assertions.ApiAssertions.assertStatus;
import static com.dikahadir.api.assertions.ApiAssertions.assertSuccessTrue;

/**
 * SIT API cases API-ESS-SCK-001 .. API-ESS-SCK-002 (sick leave with medical certificate).
 */
@Epic("HADIR SIT API")
@Feature("Karyawan - Pengajuan Sakit")
public class EmployeeSickTest {

    private final RequestClient requestClient = new RequestClient(Role.EMPLOYEE_PKWT);

    @Test(groups = {"sick", "mutation"}, priority = 1)
    @Story("Pengajuan sakit dengan surat dokter")
    @TmsLink("API-ESS-SCK-001")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi pengajuan sakit disertai tanggal mulai, tanggal selesai dan lampiran surat dokter.")
    public void submitSickRequestWithDocument() {
        Response response = requestClient.sick(
                DateUtils.daysAheadIso(3),
                DateUtils.daysAheadIso(4),
                List.of(Map.of("document", "surat_keterangan_dokter_" + DateUtils.uniqueSuffix() + ".jpg")));

        assertStatus(response, 200);
        assertSuccessTrue(response);
        assertMessageContains(response, "Sukses request sakit");
    }

    @Test(groups = {"sick", "mutation"}, priority = 2)
    @Story("Pengajuan sakit tanpa surat dokter")
    @TmsLink("API-ESS-SCK-002")
    @Severity(SeverityLevel.NORMAL)
    @Description("Memverifikasi penolakan pengajuan sakit tanpa lampiran surat dokter.")
    public void submitSickRequestWithoutDocument() {
        Response response = requestClient.sick(
                DateUtils.daysAheadIso(5),
                DateUtils.daysAheadIso(6),
                List.of());

        assertStatus(response, 400);
        assertErrorEnvelope(response, "BadRequest", 400);
        assertMessageContains(response, "Lampiran surat dokter wajib disertakan");
    }
}
