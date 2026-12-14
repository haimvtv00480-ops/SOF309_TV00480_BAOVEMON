package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketPricingServiceTest {
    private TicketPricingService pricingService;

    @BeforeEach
    void setUp() {
        pricingService = new TicketPricingService();
    }

    @ParameterizedTest(name = "TC_JU_09: price={0}, qty={1}, promo={2} -> IllegalArgumentException")
    @CsvSource({
            "0, 1, ''",
            "-50000, 2, ''",
            "100000, 0, ''",
            "100000, -1, ''",
            "100000, 2, INVALID50"
    })
    @DisplayName("TC_JU_09: Tính giá vé với đầu vào hoặc mã khuyến mãi không hợp lệ")
    void testCalculateTotalInvalidInputs(double ticketPrice, int quantity, String promoCode) {
        assertThrows(IllegalArgumentException.class,
                () -> pricingService.calculateTotal(ticketPrice, quantity, promoCode));
    }

    @ParameterizedTest(name = "TC_JU_10: price={0}, qty={1}, promo={2} -> expected={3}")
    @CsvSource(value = {
            "100000, 1, NULL, 100000",
            "100000, 3, '', 300000",
            "100000, 4, '   ', 360000",
            "100000, 7, NULL, 630000",
            "100000, 8, NULL, 680000",
            "100000, 10, NULL, 850000",
            "33333.33, 1, NULL, 33333",
            "99999.6, 1, NULL, 100000"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_10: Giảm giá theo bậc số lượng 1-3, 4-7, >=8 và làm tròn hàng đơn vị")
    void testBulkDiscountTiersAndRounding(double ticketPrice, int quantity, String promoCode, double expected) {
        assertEquals(expected, pricingService.calculateTotal(ticketPrice, quantity, promoCode));
    }

    @Test
    @DisplayName("TC_JU_11: Áp dụng mã POPCORN20 dưới ngưỡng 400k, tại ngưỡng 400k và chạm trần 150k")
    void testPromoPopcorn20BoundariesAndCap() {
        double belowThreshold = pricingService.calculateTotal(100_000, 4, "POPCORN20");
        double atThresholdCaseInsensitive = pricingService.calculateTotal(200_000, 2, "  popcorn20  ");
        double cappedDiscount = pricingService.calculateTotal(125_000, 8, "POPCORN20");

        assertAll(
                () -> assertEquals(360_000.0, belowThreshold),
                () -> assertEquals(320_000.0, atThresholdCaseInsensitive),
                () -> assertEquals(700_000.0, cappedDiscount)
        );
    }

    @Test
    @DisplayName("TC_JU_12: Áp dụng mã MEMBER10 dưới ngưỡng 200k, tại ngưỡng 200k và kiểm tra trần 80k (BR-PRICE-03)")
    void testPromoMember10BoundariesAndMaxCap() {
        double belowThreshold = pricingService.calculateTotal(50_000, 3, "MEMBER10");
        double atThreshold = pricingService.calculateTotal(100_000, 2, " member10 ");
        // 200_000 * 8 = 1_600_000 -> bulk 15% => afterBulk = 1_360_000 -> 10% = 136_000 > MAX_CAP 80_000
        double cappedAt80k = pricingService.calculateTotal(200_000, 8, "MEMBER10");

        assertAll(
                () -> assertEquals(150_000.0, belowThreshold),
                () -> assertEquals(180_000.0, atThreshold),
                () -> assertEquals(1_280_000.0, cappedAt80k,
                        "MEMBER10 phải bị giới hạn mức giảm tối đa 80.000 VNĐ theo BR-PRICE-03")
        );
    }
}
