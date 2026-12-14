package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShowServiceTest {
    private ShowService showService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        showService = new ShowService();
    }

    @Test
    @DisplayName("TC_JU_05: Tạo suất chiếu hợp lệ, chuẩn hóa mã và kiểm tra biên min/max")
    void testCreateShowValidAndBoundaries() {
        MovieShow normal = showService.create("  mv-901  ", "  Inside Out 2  ", 95000, 0, "  Animation  ");
        MovieShow minBoundary = showService.create("A-1", "Up", 1, 0, "A");
        MovieShow maxBoundary = showService.create(
                "MV-123456789012",
                "T".repeat(100),
                5_000_000.0,
                500,
                "G".repeat(50)
        );

        assertAll(
                () -> assertNotNull(normal),
                () -> assertEquals("MV-901", normal.getCode()),
                () -> assertEquals("Inside Out 2", normal.getTitle()),
                () -> assertEquals(0, normal.getSeats()),
                () -> assertEquals("Animation", normal.getGenre()),
                () -> assertNotNull(showService.findById(normal.getId())),
                () -> assertEquals("A-1", minBoundary.getCode()),
                () -> assertEquals(1.0, minBoundary.getTicketPrice()),
                () -> assertEquals("MV-123456789012", maxBoundary.getCode()),
                () -> assertEquals(100, maxBoundary.getTitle().length()),
                () -> assertEquals(5_000_000.0, maxBoundary.getTicketPrice()),
                () -> assertEquals(500, maxBoundary.getSeats()),
                () -> assertEquals(50, maxBoundary.getGenre().length())
        );
    }

    @Test
    @DisplayName("TC_JU_06: Tạo suất chiếu vi phạm ràng buộc dữ liệu và giá trị biên")
    void testCreateShowValidationAndBoundaryErrors() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create(null, "Film", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("   ", "Film", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("AB", "Film", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-1234567890123", "Film", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV_999", "Film", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("mv-001", "Film", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-701", null, 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-702", "   ", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-703", "A", 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-704", "T".repeat(101), 90000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-705", "Film", 0, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-706", "Film", -1000, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-707", "Film", 5_000_001, 10, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-708", "Film", 90000, -1, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-709", "Film", 90000, 501, "Action")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-710", "Film", 90000, 10, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-711", "Film", 90000, 10, "   ")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> showService.create("MV-712", "Film", 90000, 10, "G".repeat(51)))
        );
    }

    @Test
    @DisplayName("TC_JU_07: Cập nhật giữ nguyên mã, lỗi trùng mã, lỗi ID không tồn tại và xóa")
    void testUpdateAndDeleteShow() {
        MovieShow updated = showService.update(1, "mv-001", "Mai 2024 Director Cut", 105000, 100, "Drama");
        assertAll(
                () -> assertEquals(1, updated.getId()),
                () -> assertEquals("MV-001", updated.getCode()),
                () -> assertEquals("Mai 2024 Director Cut", updated.getTitle()),
                () -> assertEquals(105000, updated.getTicketPrice()),
                () -> assertEquals(100, updated.getSeats())
        );

        assertThrows(IllegalArgumentException.class,
                () -> showService.update(1, "MV-002", "Trung ma", 90000, 10, "Drama"));

        IllegalArgumentException updateNotFound = assertThrows(IllegalArgumentException.class,
                () -> showService.update(999, "MV-999", "Khong ton tai", 90000, 10, "Drama"));
        assertTrue(updateNotFound.getMessage().contains("999"));

        showService.delete(5);
        assertNull(showService.findById(5));

        IllegalArgumentException deleteAgain = assertThrows(IllegalArgumentException.class,
                () -> showService.delete(5));
        assertTrue(deleteAgain.getMessage().contains("5"));
    }

    @Test
    @DisplayName("TC_JU_08: Tìm kiếm suất chiếu theo keyword rỗng/null, code, title và genre")
    void testSearchShows() {
        List<MovieShow> allNull = showService.search(null);
        List<MovieShow> allBlank = showService.search("   ");
        List<MovieShow> byCode = showService.search("mv-002");
        List<MovieShow> byTitle = showService.search("DUNE");
        List<MovieShow> byGenre = showService.search("sci-fi");
        List<MovieShow> empty = showService.search("khongtontai");

        assertAll(
                () -> assertEquals(5, allNull.size()),
                () -> assertEquals(5, allBlank.size()),
                () -> assertEquals(1, byCode.size()),
                () -> assertEquals("MV-002", byCode.get(0).getCode()),
                () -> assertEquals(1, byTitle.size()),
                () -> assertEquals("Dune Part Two", byTitle.get(0).getTitle()),
                () -> assertEquals(2, byGenre.size()),
                () -> assertTrue(empty.isEmpty())
        );
    }
}
