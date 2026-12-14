package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {
    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với username trim/case-insensitive")
    void testLoginSuccessCaseInsensitiveAndTrim() {
        User admin = authService.login("  ADMIN  ", "Admin123");
        User staff = authService.login("staff", "Staff123");

        assertAll(
                () -> assertNotNull(admin),
                () -> assertEquals("admin", admin.getUsername()),
                () -> assertEquals("ADMIN", admin.getRole()),
                () -> assertTrue(admin.isActive()),
                () -> assertNotNull(staff),
                () -> assertEquals("staff", staff.getUsername()),
                () -> assertEquals("USER", staff.getRole()),
                () -> assertTrue(staff.isActive())
        );
    }

    @Test
    @DisplayName("TC_JU_02: Đăng nhập thất bại trả về null và tài khoản bị khóa ném IllegalStateException")
    void testLoginFailureAndLockedAccount() {
        assertAll(
                () -> assertNull(authService.login(null, "Admin123")),
                () -> assertNull(authService.login("   ", "Admin123")),
                () -> assertNull(authService.login("admin", null)),
                () -> assertNull(authService.login("admin", "")),
                () -> assertNull(authService.login("admin", "admin123")),
                () -> assertNull(authService.login("unknown_user", "Admin123"))
        );

        IllegalStateException lockedEx = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertTrue(lockedEx.getMessage().contains("Tài khoản đã bị khóa"));
    }

    static Stream<Object[]> passwordPolicyCases() {
        return Stream.of(
                new Object[]{"Abc123", true},
                new Object[]{"a".repeat(31) + "1", true},
                new Object[]{"Pass@123", true},
                new Object[]{null, false},
                new Object[]{"", false},
                new Object[]{"Abc12", false},
                new Object[]{"a".repeat(32) + "1", false},
                new Object[]{"Abc 123", false},
                new Object[]{"Abc\t123", false},
                new Object[]{"Abcdef", false},
                new Object[]{"123456", false}
        );
    }

    @ParameterizedTest(name = "TC_JU_03: password={0} -> valid={1}")
    @MethodSource("passwordPolicyCases")
    @DisplayName("TC_JU_03: Kiểm tra chính sách mật khẩu và giá trị biên độ dài 6..32")
    void testPasswordPolicy(String password, boolean expectedValid) {
        assertEquals(expectedValid, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_04: Đăng ký tài khoản hợp lệ động và kiểm tra các lỗi đầu vào")
    void testRegisterSuccessAndValidationErrors() {
        String ts = String.valueOf(System.currentTimeMillis() % 1_000_000L);
        String dynamicUser = "user_" + ts;
        String dynamicEmail = dynamicUser + "@cinema.local";

        User created = authService.register("  " + dynamicUser + "  ", "  " + dynamicEmail + "  ", "Pass123", "Pass123");

        assertAll(
                () -> assertNotNull(created),
                () -> assertTrue(created.getId() > 3),
                () -> assertEquals(dynamicUser, created.getUsername()),
                () -> assertEquals(dynamicEmail, created.getEmail()),
                () -> assertEquals("USER", created.getRole()),
                () -> assertTrue(created.isActive())
        );

        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("ab", "ab@cinema.local", "Pass123", "Pass123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("a".repeat(21), "long@cinema.local", "Pass123", "Pass123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("user-1", "u1@cinema.local", "Pass123", "Pass123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("ADMIN", "newadmin@cinema.local", "Pass123", "Pass123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u1", "invalid-email", "Pass123", "Pass123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u2", "ADMIN@CINEMA.LOCAL", "Pass123", "Pass123")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u3", "u3@cinema.local", "123456", "123456")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> authService.register("valid_u4", "u4@cinema.local", "Pass123", "Pass124"))
        );
        assertFalse(authService.isValidPassword("123456"));
    }
}
