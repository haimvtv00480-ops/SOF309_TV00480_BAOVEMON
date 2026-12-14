package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RegisterServletTestNG extends BaseServletTestNG {
    private AuthService authService;
    private RegisterServlet registerServlet;

    @BeforeMethod(alwaysRun = true)
    public void initServlet() {
        authService = mock(AuthService.class);
        registerServlet = new RegisterServlet(authService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: RegisterServlet doGet và doPost đăng ký thành công")
    public void testRegisterDoGetAndDoPostSuccess() throws Exception {
        registerServlet.doGet(request, response);
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);

        setUpMocks();
        initServlet();
        when(request.getParameter("username")).thenReturn("new_member");
        when(request.getParameter("email")).thenReturn("member@cinema.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("new_member", "member@cinema.local", "Pass123", "Pass123"))
                .thenReturn(new User(4, "new_member", "member@cinema.local", "Pass123", "USER", true));

        registerServlet.doPost(request, response);

        verify(request).setAttribute(eq("success"), contains("Đăng ký thành công"));
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: RegisterServlet.doPost lỗi validation giữ lại username/email")
    public void testRegisterDoPostValidationError() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("new@cinema.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("admin", "new@cinema.local", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        registerServlet.doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request).setAttribute("username", "admin");
        verify(request).setAttribute("email", "new@cinema.local");
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }
}
