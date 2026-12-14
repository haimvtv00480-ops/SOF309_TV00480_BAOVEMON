package com.demo.testng;

import com.demo.model.MovieShow;
import com.demo.model.User;
import com.demo.service.ShowService;
import com.demo.servlet.ShowServlet;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class ShowServletTestNG extends BaseServletTestNG {
    private ShowService showService;
    private ShowServlet showServlet;
    private User loggedInUser;

    @BeforeMethod(alwaysRun = true)
    public void initServlet() {
        showService = mock(ShowService.class);
        showServlet = new ShowServlet(showService);
        loggedInUser = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
    }

    private void mockAuthenticatedSession() {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(loggedInUser);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_07: ShowServlet doGet & doPost khi chưa đăng nhập phải redirect /login (BR-SHOW-01)")
    public void testUnauthenticatedGetAndPostRedirectToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        showServlet.doGet(request, response);
        verify(response).sendRedirect("/login");
        verifyNoInteractions(showService);

        setUpMocks();
        initServlet();
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        showServlet.doPost(request, response);
        verify(response).sendRedirect("/login");
        verifyNoInteractions(showService);
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: ShowServlet.doGet hiển thị tất cả và tìm kiếm theo keyword")
    public void testDoGetAuthenticatedListAndSearch() throws Exception {
        mockAuthenticatedSession();
        List<MovieShow> allShows = List.of(new MovieShow(1, "MV-001", "Mai 2024", 95000, 120, "Romance"));
        when(request.getParameter("keyword")).thenReturn(null);
        when(showService.findAll()).thenReturn(allShows);

        showServlet.doGet(request, response);

        verify(showService).findAll();
        verify(request).setAttribute("shows", allShows);
        verify(request).getRequestDispatcher("/WEB-INF/views/shows.jsp");
        verify(dispatcher).forward(request, response);

        setUpMocks();
        initServlet();
        mockAuthenticatedSession();
        List<MovieShow> filtered = List.of(new MovieShow(2, "MV-002", "Dune Part Two", 120000, 85, "Sci-Fi"));
        when(request.getParameter("keyword")).thenReturn("Sci-Fi");
        when(showService.search("Sci-Fi")).thenReturn(filtered);

        showServlet.doGet(request, response);

        verify(showService).search("Sci-Fi");
        verify(request).setAttribute("shows", filtered);
        verify(request).setAttribute("keyword", "Sci-Fi");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: ShowServlet.doPost tạo mới, cập nhật và lỗi định dạng số")
    public void testDoPostCreateUpdateAndInvalidNumber() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("MV-010");
        when(request.getParameter("title")).thenReturn("Conan 27");
        when(request.getParameter("ticketPrice")).thenReturn("90000");
        when(request.getParameter("seats")).thenReturn("100");
        when(request.getParameter("genre")).thenReturn("Animation");
        when(showService.findAll()).thenReturn(List.of());

        showServlet.doPost(request, response);

        verify(showService).create("MV-010", "Conan 27", 90000.0, 100, "Animation");
        verify(request).setAttribute(eq("success"), contains("Thêm"));
        verify(dispatcher).forward(request, response);

        // Cập nhật theo ID
        setUpMocks();
        initServlet();
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getParameter("code")).thenReturn("MV-001");
        when(request.getParameter("title")).thenReturn("Mai Updated");
        when(request.getParameter("ticketPrice")).thenReturn("110000");
        when(request.getParameter("seats")).thenReturn("80");
        when(request.getParameter("genre")).thenReturn("Romance");
        when(showService.findAll()).thenReturn(List.of());

        showServlet.doPost(request, response);

        verify(showService).update(1, "MV-001", "Mai Updated", 110000.0, 80, "Romance");
        verify(request).setAttribute(eq("success"), contains("Cập nhật"));

        // Lỗi định dạng số
        setUpMocks();
        initServlet();
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("ticketPrice")).thenReturn("abc");
        when(request.getParameter("seats")).thenReturn("10");
        when(showService.findAll()).thenReturn(List.of());

        showServlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), contains("hợp lệ"));
        verify(request).setAttribute(eq("shows"), anyList());
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_10: ShowServlet.doPost xóa thành công và xóa ID không tồn tại")
    public void testDoPostDeleteSuccessAndNotFound() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");
        when(showService.findAll()).thenReturn(List.of());

        showServlet.doPost(request, response);

        verify(showService).delete(1);
        verify(request).setAttribute(eq("success"), contains("xóa"));
        verify(dispatcher).forward(request, response);

        setUpMocks();
        initServlet();
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("999");
        doThrow(new IllegalArgumentException("Không tìm thấy suất chiếu với ID: 999"))
                .when(showService).delete(999);
        when(showService.findAll()).thenReturn(List.of());

        showServlet.doPost(request, response);

        verify(request).setAttribute("error", "Không tìm thấy suất chiếu với ID: 999");
        verify(dispatcher).forward(request, response);
    }
}
