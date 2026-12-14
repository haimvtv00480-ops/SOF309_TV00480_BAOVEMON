package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.BaseSeleniumTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với admin và đăng xuất về /login")
    void testLoginSuccessAndLogout() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");

        ShowsPage showsPage = new ShowsPage(driver);
        assertAll(
                () -> assertTrue(showsPage.isOnShowsPage()),
                () -> assertTrue(showsPage.getWelcomeText().contains("admin"))
        );

        showsPage.logout();
        assertTrue(new LoginPage(driver).isOnLoginPage());
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại sai mật khẩu và tài khoản bị khóa")
    void testLoginFailureWrongPasswordAndLockedAccount() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "WrongPass1");
        assertAll(
                () -> assertTrue(loginPage.isOnLoginPage()),
                () -> assertTrue(loginPage.getErrorMessage().contains("không đúng"))
        );

        loginPage.login("locked", "Locked123");
        assertAll(
                () -> assertTrue(loginPage.isOnLoginPage()),
                () -> assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"))
        );
    }
}
