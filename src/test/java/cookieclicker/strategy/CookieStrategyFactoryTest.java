package cookieclicker.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class CookieStrategyFactoryTest {

    private final CookieStrategyFactory factory = new CookieStrategyFactory();

    @Test
    void eachMethodMakesItsStrategy() {
        assertInstanceOf(NormalCookieStrategy.class, factory.newNormalStrategy());
        assertInstanceOf(OatmealRaisinCookieStrategy.class, factory.newOatmealRaisinStrategy());
        assertInstanceOf(ChocolateChipCookieStrategy.class, factory.newChocolateChipStrategy());
        assertInstanceOf(SugarCookieStrategy.class, factory.newSugarStrategy());
    }

    @Test
    void eachCallMakesANewStrategy() {
        assertNotSame(factory.newChocolateChipStrategy(), factory.newChocolateChipStrategy());
    }

}
