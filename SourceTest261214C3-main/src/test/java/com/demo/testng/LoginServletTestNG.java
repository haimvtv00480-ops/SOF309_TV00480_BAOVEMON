package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LoginServletTestNG extends BaseServletTestNG {
    private AuthService authService;
    private LoginServlet loginServlet;

    @BeforeMethod(alwaysRun = true)
    public void initServlet() {
        authService = mock(AuthService.class);
        loginServlet = new LoginServlet(authService);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward login.jsp")
    public void testDoGetUnauthenticatedForwardsLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        loginServlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập phải redirect /shows (BR-AUTH-01)")
    public void testDoGetAuthenticatedMustRedirectToShows() throws Exception {
        User currentUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(currentUser);

        loginServlet.doGet(request, response);

        verify(response).sendRedirect("/shows");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_03: LoginServlet.doPost thành công, sai thông tin và tài khoản bị khóa")
    public void testDoPostLoginSuccessFailureAndLocked() throws Exception {
        User admin = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(request.getSession(true)).thenReturn(session);
        when(authService.login("admin", "Admin123")).thenReturn(admin);

        loginServlet.doPost(request, response);

        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/shows");

        // Nhánh sai thông tin đăng nhập
        setUpMocks();
        initServlet();
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("wrong");
        when(authService.login("admin", "wrong")).thenReturn(null);

        loginServlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("không đúng"));
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);

        // Nhánh tài khoản bị khóa
        setUpMocks();
        initServlet();
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }
}
