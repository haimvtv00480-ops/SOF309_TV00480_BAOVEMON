package com.demo.testng;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Listeners(ExtentReportListener.class)
public abstract class BaseServletTestNG {
    static {
        // Cho phép ByteBuddy của Mockito 5.14.2 hoạt động trên JDK 25+ khi chạy cục bộ
        if (System.getProperty("net.bytebuddy.experimental") == null) {
            System.setProperty("net.bytebuddy.experimental", "true");
        }
    }

    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUpMocks() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }
}
