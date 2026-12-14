package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.BaseSeleniumTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản động thành công và đăng nhập lại vào /shows")
    void testRegisterSuccessAndLogin() {
        String username = uniqueUsername();
        String email = username + "@cinema.local";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass123", "Pass123");

        LoginPage loginPage = new LoginPage(driver);
        assertAll(
                () -> assertTrue(loginPage.isOnLoginPage()),
                () -> assertTrue(loginPage.getSuccessMessage().contains("Đăng ký thành công"))
        );

        loginPage.login(username, "Pass123");
        ShowsPage showsPage = new ShowsPage(driver);
        assertAll(
                () -> assertTrue(showsPage.isOnShowsPage()),
                () -> assertTrue(showsPage.getWelcomeText().contains(username))
        );
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi xác nhận mật khẩu không khớp và giữ lại username/email")
    void testRegisterFailMismatchedConfirmPassword() {
        String username = uniqueUsername();
        String email = username + "@cinema.local";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass123", "WrongPass1");

        assertAll(
                () -> assertTrue(registerPage.isOnRegisterPage()),
                () -> assertTrue(registerPage.getErrorMessage().contains("Xác nhận mật khẩu không khớp")),
                () -> assertEquals(username, registerPage.getUsernameValue()),
                () -> assertEquals(email, registerPage.getEmailValue())
        );
    }
}
