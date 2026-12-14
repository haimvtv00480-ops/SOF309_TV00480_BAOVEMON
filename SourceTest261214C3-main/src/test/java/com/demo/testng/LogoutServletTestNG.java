package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LogoutServletTestNG extends BaseServletTestNG {
    private LogoutServlet logoutServlet;

    @BeforeMethod(alwaysRun = true)
    public void initServlet() {
        logoutServlet = new LogoutServlet(mock(AuthService.class));
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_06: LogoutServlet.doGet và doPost hủy session và redirect /login")
    public void testLogoutDoGetAndDoPost() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        logoutServlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");

        setUpMocks();
        initServlet();
        when(request.getSession(false)).thenReturn(null);

        logoutServlet.doPost(request, response);

        verify(response).sendRedirect("/login");
    }
}
