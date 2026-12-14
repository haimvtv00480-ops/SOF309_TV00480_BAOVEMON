package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.BaseSeleniumTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShowSeleniumTest extends BaseSeleniumTest {

    private ShowsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");
        ShowsPage showsPage = new ShowsPage(driver);
        assertTrue(showsPage.isOnShowsPage());
        return showsPage;
    }

    @Test
    @DisplayName("TC_SE_05: Chưa đăng nhập vào /shows bị chặn & thêm suất chiếu động mới")
    void testUnauthenticatedGuardAndCreateShow() {
        ShowsPage showsPage = new ShowsPage(driver);
        showsPage.open(baseUrl);
        assertTrue(new LoginPage(driver).isOnLoginPage(), "Chưa đăng nhập truy cập /shows phải chuyển về /login");

        showsPage = loginAsAdmin();
        String dynamicCode = uniqueShowCode();
        String dynamicTitle = "Movie " + dynamicCode;

        showsPage.fillAndSaveShow(dynamicCode, dynamicTitle, "95000", "80", "Action");

        ShowsPage finalShowsPage = showsPage;
        assertAll(
                () -> assertTrue(finalShowsPage.getSuccessMessage().contains("Thêm suất chiếu mới thành công")),
                () -> assertTrue(finalShowsPage.hasShowCode(dynamicCode)),
                () -> assertTrue(finalShowsPage.getRowTextByCode(dynamicCode).contains(dynamicTitle))
        );
    }

    @Test
    @DisplayName("TC_SE_06: Cập nhật suất chiếu qua nút Sửa (#btn-edit-{id})")
    void testUpdateShowViaEditButton() {
        ShowsPage showsPage = loginAsAdmin();
        String dynamicCode = uniqueShowCode();
        String updatedTitle = "Updated " + dynamicCode;

        showsPage.fillAndSaveShow(dynamicCode, "Original " + dynamicCode, "100000", "50", "Drama");
        assertTrue(showsPage.hasShowCode(dynamicCode));

        showsPage.clickEditByCode(dynamicCode);
        assertFalse(showsPage.getFormShowIdValue().isEmpty(), "#show-id phải được điền khi bấm Sửa");

        showsPage.fillAndSaveShow(dynamicCode, updatedTitle, "135000", "45", "Sci-Fi");

        assertAll(
                () -> assertTrue(showsPage.getSuccessMessage().contains("Cập nhật suất chiếu thành công")),
                () -> assertTrue(showsPage.getRowTextByCode(dynamicCode).contains(updatedTitle)),
                () -> assertTrue(showsPage.getRowTextByCode(dynamicCode).contains("45"))
        );
    }

    @Test
    @DisplayName("TC_SE_07: Xóa suất chiếu qua nút Xóa (#btn-delete-{id})")
    void testDeleteShowViaDeleteButton() {
        ShowsPage showsPage = loginAsAdmin();
        String dynamicCode = uniqueShowCode();

        showsPage.fillAndSaveShow(dynamicCode, "To Delete " + dynamicCode, "85000", "30", "Comedy");
        assertTrue(showsPage.hasShowCode(dynamicCode));

        showsPage.clickDeleteByCode(dynamicCode);

        assertAll(
                () -> assertTrue(showsPage.getSuccessMessage().contains("Đã xóa suất chiếu thành công")),
                () -> assertFalse(showsPage.hasShowCode(dynamicCode))
        );
    }

    @Test
    @DisplayName("TC_SE_08: Tìm kiếm suất chiếu trên UI qua #search-input và #btn-search (BR-SHOW-08)")
    void testSearchShowOnUi() {
        ShowsPage showsPage = loginAsAdmin();
        showsPage.search("Dune");

        List<String> visibleCodes = showsPage.getVisibleShowCodes();
        assertAll(
                () -> assertTrue(visibleCodes.contains("MV-002"), "Kết quả tìm 'Dune' phải chứa MV-002"),
                () -> assertFalse(visibleCodes.contains("MV-001"), "Kết quả tìm 'Dune' không được chứa MV-001"),
                () -> assertEquals(1, visibleCodes.size(), "Kết quả tìm 'Dune' chỉ được trả về đúng 1 suất chiếu")
        );
    }
}
