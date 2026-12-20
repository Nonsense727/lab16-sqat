package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "7, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "66, 4000",
        "120, 4000"
    })
    @DisplayName("basePrice: ангиудын зааг утгууд (BVA)")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) нь exception шиднэ")
    @CsvSource({"-1", "121"})
    @DisplayName("basePrice: муж хэтэрсэн нас")
    void basePriceInvalidAgeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30, false, 1, 10000",
        "30, true, 1, 12000",
        "12, true, 1, 6000",
        "70, true, 1, 4800",
        "3, true, 1, 0"
    })
    @DisplayName("finalPrice: weekend +20% нэмэгдэл")
    void finalPriceWeekendSurcharge(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30, false, 9, 10000",
        "30, true, 9, 12000",
        "30, true, 10, 10200",
        "12, true, 10, 5100",
        "65, false, 10, 3400",
        "6, false, 1, 5000",
        "5, false, 1, 0",
        "64, false, 1, 10000",
        "65, false, 1, 4000",
        "120, false, 1, 4000"
    })
    @DisplayName("finalPrice: бүлгийн хөнгөлөлт ба насны заагууд")
    void finalPriceGroupAndAgeBoundaries(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "17, true, 10, 5100",
        "18, true, 10, 10200",
        "120, true, 10, 4080",
        "5, true, 10, 0"
    })
    @DisplayName("finalPrice: бүрэн хослолын заагууд")
    void finalPriceFullCombinationBoundaries(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @Test
    @DisplayName("finalPrice: санамсаргүй тохиолдолд шинжүүд хадгалагдана")
    void finalPricePropertiesHoldForRandomCases() {
        Random random = new Random(42);
        for (int i = 0; i < 300; i++) {
            int age = random.nextInt(121);
            boolean weekend = random.nextBoolean();
            int groupSize = 1 + random.nextInt(20);
            int price = tp.finalPrice(age, weekend, groupSize);
            assertTrue(price >= 0, "үнэ сөрөг биш байх ёстой: " + price);
            assertTrue(tp.finalPrice(age, weekend, 10) <= tp.finalPrice(age, weekend, 9),
                    "бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс ихгүй байх ёстой");
            assertTrue(tp.finalPrice(age, true, 1) >= tp.finalPrice(age, false, 1),
                    "weekend үнэ weekday-ээс багагүй байх ёстой");
        }
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) нь exception шиднэ")
    @CsvSource({
        "-1, false, 1",
        "121, false, 1",
        "30, false, -1",
        "30, true, 0"
    })
    @DisplayName("finalPrice: хүчингүй оролт")
    void finalPriceInvalidInputThrows(int age, boolean weekend, int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, weekend, groupSize));
    }
}
