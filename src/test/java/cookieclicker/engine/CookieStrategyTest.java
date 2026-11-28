package cookieclicker.engine;

import cookieclicker.model.Cookie;
import cookieclicker.model.Player;
import cookieclicker.strategy.ChocolateChipCookieStrategy;
import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import cookieclicker.strategy.SugarCookieStrategy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Each strategy is a different rule for what a click earns.
class CookieStrategyTest {

    private static final int SUGAR_MAX_CLICKS = 200;

    private static List<Integer> payouts(CookieStrategy strategy, int clicks, int maxClicks) {
        List<Integer> paid = new ArrayList<>();
        for (int number = 1; number <= clicks; number++) {
            paid.add(strategy.dollarsFor(new Click(number, maxClicks)));
        }
        return paid;
    }

    @Test
    void normalPaysTheSameEveryClick() {
        assertEquals(List.of(1, 1, 1, 1, 1), payouts(new NormalCookieStrategy(), 5, Cookie.UNLIMITED));
    }

    @Test
    void oatmealRaisinPaysABonusOnEveryTenthClick() {
        CookieStrategy oatmeal = new OatmealRaisinCookieStrategy();

        assertEquals(2, oatmeal.dollarsFor(new Click(1, 100)));
        assertEquals(2, oatmeal.dollarsFor(new Click(9, 100)));
        assertEquals(12, oatmeal.dollarsFor(new Click(10, 100)));
        assertEquals(2, oatmeal.dollarsFor(new Click(11, 100)));
        assertEquals(12, oatmeal.dollarsFor(new Click(20, 100)));
    }

    @Test
    void oatmealRaisinAveragesThreeDollarsAClick() {
        int total = payouts(new OatmealRaisinCookieStrategy(), 100, 100).stream().mapToInt(Integer::intValue).sum();

        assertEquals(300, total);
    }

    @Test
    void chocolateChipUsuallyPaysFour() {
        CookieStrategy chip = new ChocolateChipCookieStrategy(TestCookies.fixedRoll(0.20));

        assertEquals(4, chip.dollarsFor(new Click(1, 150)));
    }

    @Test
    void chocolateChipSometimesFindsABigChunk() {
        CookieStrategy chip = new ChocolateChipCookieStrategy(TestCookies.fixedRoll(0.19));

        assertEquals(20, chip.dollarsFor(new Click(1, 150)));
    }

    @Test
    void sugarRushesForHalfItsClicksThenCrashes() {
        CookieStrategy sugar = new SugarCookieStrategy();

        assertEquals(16, sugar.dollarsFor(new Click(1, SUGAR_MAX_CLICKS)));
        assertEquals(16, sugar.dollarsFor(new Click(SUGAR_MAX_CLICKS / 2, SUGAR_MAX_CLICKS)));
        assertEquals(4, sugar.dollarsFor(new Click(SUGAR_MAX_CLICKS / 2 + 1, SUGAR_MAX_CLICKS)));
        assertEquals(4, sugar.dollarsFor(new Click(SUGAR_MAX_CLICKS, SUGAR_MAX_CLICKS)));
    }

    @Test
    void sugarWithNoClickLimitNeverCrashes() {
        assertEquals(16, new SugarCookieStrategy().dollarsFor(new Click(10_000, Cookie.UNLIMITED)));
    }

    @Test
    void theClickNumberStartsAtOneAndCountsTheCookiesClicks() {
        Player player = new Player();
        Game game = new Game(player, List.of(new Cookie("Sugar", new SugarCookieStrategy(), 0, 4)));

        List<Integer> paid = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            int before = player.getDollars();
            game.clickCurrentCookie();
            paid.add(player.getDollars() - before);
        }

        assertEquals(List.of(16, 16, 4, 4), paid);
    }

    @Test
    void eachStrategyDescribesItsRule() {
        assertEquals("$1 every click", new NormalCookieStrategy().describe());
        assertEquals("$2, +$10 every 10th click", new OatmealRaisinCookieStrategy().describe());
        assertEquals("$4, 20% chance of $20", new ChocolateChipCookieStrategy().describe());
        assertEquals("$16 for half its clicks, then $4", new SugarCookieStrategy().describe());
    }

}
