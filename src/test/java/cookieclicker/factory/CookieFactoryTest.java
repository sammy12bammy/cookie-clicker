package cookieclicker.factory;

import cookieclicker.model.Cookie;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class CookieFactoryTest {

    @Test
    void createBuildsTheCookieForThatType() {
        Cookie chip = CookieFactory.create(CookieType.CHOCOLATE_CHIP);

        assertEquals("Chocolate Chip", chip.getName());
        assertEquals(100, chip.getPrice());
        assertEquals(150, chip.getMaxClicks());
        assertEquals("$4, 20% chance of $20", chip.describeEarnings());
    }

    @Test
    void everyTypeGetsItsOwnClickRule() {
        List<String> rules = Arrays.stream(CookieType.values())
                .map(type -> CookieFactory.create(type).describeEarnings())
                .toList();

        assertEquals(List.of(
                "$1 every click",
                "$2, +$10 every 10th click",
                "$4, 20% chance of $20",
                "$16 for half its clicks, then $4"), rules);
    }

    @Test
    void normalIsFreeAndNeverWearsOut() {
        Cookie normal = CookieFactory.create(CookieType.NORMAL);

        assertEquals(0, normal.getPrice());
        assertFalse(normal.hasClickLimit());
    }

    @Test
    void eachCallMakesANewUnboughtCookie() {
        Cookie first = CookieFactory.create(CookieType.SUGAR);
        Cookie second = CookieFactory.create(CookieType.SUGAR);

        assertNotSame(first, second);
        assertFalse(first.isOwned());
        assertFalse(second.isOwned());
    }

    @Test
    void createAllMakesOneOfEachTypeInJarOrder() {
        List<String> names = CookieFactory.createAll().stream().map(Cookie::getName).toList();

        assertEquals(List.of("Normal", "Oatmeal Raisin", "Chocolate Chip", "Sugar"), names);
    }

    @Test
    void cookiesGetMoreExpensiveInJarOrder() {
        List<Integer> prices = CookieFactory.createAll().stream().map(Cookie::getPrice).toList();

        assertEquals(List.of(0, 25, 100, 500), prices);
    }

}
