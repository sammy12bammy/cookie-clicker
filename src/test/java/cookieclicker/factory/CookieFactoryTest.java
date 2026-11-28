package cookieclicker.factory;

import cookieclicker.model.Cookie;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.CookieStrategyFactory;
import cookieclicker.strategy.NormalCookieStrategy;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class CookieFactoryTest {

    private final CookieFactory factory = new CookieFactory(new CookieStrategyFactory());

    @Test
    void createBuildsTheCookieForThatType() {
        Cookie chip = factory.create(CookieType.CHOCOLATE_CHIP);

        assertEquals("Chocolate Chip", chip.getName());
        assertEquals(100, chip.getPrice());
        assertEquals(150, chip.getMaxClicks());
        assertEquals("$4, 20% chance of $20", chip.describeEarnings());
    }

    @Test
    void everyTypeGetsItsOwnClickRule() {
        List<String> rules = Arrays.stream(CookieType.values())
                .map(type -> factory.create(type).describeEarnings())
                .toList();

        assertEquals(List.of(
                "$1 every click",
                "$2, +$10 every 10th click",
                "$4, 20% chance of $20",
                "$16 for half its clicks, then $4"), rules);
    }

    @Test
    void strategiesComeFromTheStrategyFactoryItWasGiven() {
        CookieStrategy everythingIsNormal = new NormalCookieStrategy();
        CookieFactory allNormal = new CookieFactory(new CookieStrategyFactory() {
            @Override
            public CookieStrategy newSugarStrategy() {
                return everythingIsNormal;
            }
        });

        Cookie sugar = allNormal.create(CookieType.SUGAR);

        assertEquals("Sugar", sugar.getName());
        assertEquals(500, sugar.getPrice());
        assertEquals("$1 every click", sugar.describeEarnings());
    }

    @Test
    void normalIsFreeAndNeverWearsOut() {
        Cookie normal = factory.create(CookieType.NORMAL);

        assertEquals(0, normal.getPrice());
        assertFalse(normal.hasClickLimit());
    }

    @Test
    void eachCallMakesANewUnboughtCookie() {
        Cookie first = factory.create(CookieType.SUGAR);
        Cookie second = factory.create(CookieType.SUGAR);

        assertNotSame(first, second);
        assertFalse(first.isOwned());
        assertFalse(second.isOwned());
    }

    @Test
    void createAllMakesOneOfEachTypeInJarOrder() {
        List<String> names = factory.createAll().stream().map(Cookie::getName).toList();

        assertEquals(List.of("Normal", "Oatmeal Raisin", "Chocolate Chip", "Sugar"), names);
    }

    @Test
    void cookiesGetMoreExpensiveInJarOrder() {
        List<Integer> prices = factory.createAll().stream().map(Cookie::getPrice).toList();

        assertEquals(List.of(0, 25, 100, 500), prices);
    }

}
