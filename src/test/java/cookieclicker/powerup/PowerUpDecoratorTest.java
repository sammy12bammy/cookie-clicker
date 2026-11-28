package cookieclicker.powerup;

import cookieclicker.model.Cookie;
import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PowerUpDecoratorTest {

    private static final CookieStrategy ONE_DOLLAR = new NormalCookieStrategy();

    private static Click click(int number) {
        return new Click(number, Cookie.UNLIMITED);
    }

    @Test
    void flatBonusAddsToEveryClick() {
        CookieStrategy buttered = new FlatBonusPowerUp(ONE_DOLLAR, 3);

        assertEquals(4, buttered.dollarsFor(click(1)));
        assertEquals("$1 every click, +$3", buttered.describe());
    }

    @Test
    void multiplierMultipliesEveryClick() {
        CookieStrategy doubled = new MultiplierPowerUp(ONE_DOLLAR, 2);

        assertEquals(2, doubled.dollarsFor(click(1)));
        assertEquals("$1 every click, x2", doubled.describe());
    }

    @Test
    void goldenClickOnlyPaysExtraOnEveryNthClick() {
        CookieStrategy golden = new GoldenClickPowerUp(ONE_DOLLAR, 5, 5);

        assertEquals(1, golden.dollarsFor(click(4)));
        assertEquals(5, golden.dollarsFor(click(5)));
        assertEquals(1, golden.dollarsFor(click(6)));
        assertEquals(5, golden.dollarsFor(click(10)));
        assertEquals("$1 every click, x5 every 5th click", golden.describe());
    }

    @Test
    void goldenClickNeedsAPositiveInterval() {
        assertThrows(IllegalArgumentException.class, () -> new GoldenClickPowerUp(ONE_DOLLAR, 0, 5));
    }

    @Test
    void aPowerUpWrapsTheInnerRuleAndKeepsItsBehaviour() {
        CookieStrategy doubledOatmeal = new MultiplierPowerUp(new OatmealRaisinCookieStrategy(), 2);

        assertEquals(4, doubledOatmeal.dollarsFor(click(1)));
        assertEquals(24, doubledOatmeal.dollarsFor(click(10)));   // ($2 + $10 bonus) x2
    }

    @Test
    void powerUpsStackAndTheOrderTheyWereBoughtInMatters() {
        CookieStrategy butterThenDouble = new MultiplierPowerUp(new FlatBonusPowerUp(ONE_DOLLAR, 1), 2);
        CookieStrategy doubleThenButter = new FlatBonusPowerUp(new MultiplierPowerUp(ONE_DOLLAR, 2), 1);

        assertEquals(4, butterThenDouble.dollarsFor(click(1)));   // ($1 + $1) x2
        assertEquals(3, doubleThenButter.dollarsFor(click(1)));   // $1 x2 + $1
        assertEquals("$1 every click, +$1, x2", butterThenDouble.describe());
        assertEquals("$1 every click, x2, +$1", doubleThenButter.describe());
    }

    @Test
    void eachPowerUpTypeWrapsItsOwnDecorator() {
        assertEquals(2, PowerUpType.EXTRA_BUTTER.wrap(ONE_DOLLAR).dollarsFor(click(1)));
        assertEquals(2, PowerUpType.DOUBLE_BAKE.wrap(ONE_DOLLAR).dollarsFor(click(1)));
        assertEquals(5, PowerUpType.GOLDEN_SPRINKLES.wrap(ONE_DOLLAR).dollarsFor(click(5)));
    }

    @Test
    void powerUpTypesDescribeTheirEffect() {
        assertEquals(List.of("+$1", "x2", "x5 every 5th click"),
                Arrays.stream(PowerUpType.values()).map(PowerUpType::describeEffect).toList());
    }

}
