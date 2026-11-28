package cookieclicker.model;

import cookieclicker.powerup.PowerUpType;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookiePowerUpTest {

    private static final int PRICE = 25;
    private static final int MAX_CLICKS = 3;
    private static final PowerUpType BUTTER = PowerUpType.EXTRA_BUTTER;
    private static final PowerUpType DOUBLE = PowerUpType.DOUBLE_BAKE;

    private Player player;
    private Cookie cookie;

    @BeforeEach
    void setUp() {
        player = new Player();
        cookie = new Cookie("Plain", new NormalCookieStrategy(), PRICE, MAX_CLICKS);
    }

    private void buyCookie() {
        player.addDollars(PRICE);
        assertTrue(cookie.buy(player));
    }

    private void buyPowerUp(PowerUpType powerUp) {
        player.addDollars(powerUp.getPrice());
        assertTrue(cookie.buyPowerUp(powerUp, player));
    }

    private int earnFromOneClick() {
        int before = player.getDollars();
        cookie.click(player);
        return player.getDollars() - before;
    }

    @Test
    void anUnboughtCookieCannotTakeAPowerUp() {
        player.addDollars(BUTTER.getPrice());

        assertFalse(cookie.canTakePowerUp());
        assertFalse(cookie.buyPowerUp(BUTTER, player));

        assertEquals(BUTTER.getPrice(), player.getDollars());
        assertTrue(cookie.getPowerUps().isEmpty());
    }

    @Test
    void buyingAPowerUpPaysForItAndChangesWhatAClickEarns() {
        buyCookie();
        player.addDollars(BUTTER.getPrice() + 1);

        assertTrue(cookie.buyPowerUp(BUTTER, player));

        assertEquals(1, player.getDollars());
        assertEquals(List.of(BUTTER), cookie.getPowerUps());
        assertEquals("$1 every click, +$1", cookie.describeEarnings());
        assertEquals(2, earnFromOneClick());
    }

    @Test
    void aPowerUpThePlayerCannotAffordChangesNothing() {
        buyCookie();
        player.addDollars(BUTTER.getPrice() - 1);

        assertFalse(cookie.buyPowerUp(BUTTER, player));

        assertEquals(BUTTER.getPrice() - 1, player.getDollars());
        assertTrue(cookie.getPowerUps().isEmpty());
    }

    @Test
    void aCookieThatIsOwnedButNotInUseCanStillTakeAPowerUp() {
        buyCookie();
        cookie.deselect();

        buyPowerUp(BUTTER);

        assertEquals(List.of(BUTTER), cookie.getPowerUps());
    }

    @Test
    void powerUpsApplyInTheOrderTheyWereBought() {
        buyCookie();
        buyPowerUp(BUTTER);
        buyPowerUp(DOUBLE);

        assertEquals(List.of(BUTTER, DOUBLE), cookie.getPowerUps());
        assertEquals("$1 every click, +$1, x2", cookie.describeEarnings());
        assertEquals(4, earnFromOneClick());
    }

    @Test
    void aCookieHoldsAtMostMaxPowerUps() {
        buyCookie();
        for (int i = 0; i < Cookie.MAX_POWER_UPS; i++) {
            buyPowerUp(BUTTER);
        }
        player.addDollars(BUTTER.getPrice());

        assertFalse(cookie.canTakePowerUp());
        assertFalse(cookie.buyPowerUp(BUTTER, player));

        assertEquals(BUTTER.getPrice(), player.getDollars());
        assertEquals(Cookie.MAX_POWER_UPS, cookie.getPowerUps().size());
    }

    @Test
    void wearingOutLosesEveryPowerUp() {
        buyCookie();
        buyPowerUp(BUTTER);
        buyPowerUp(DOUBLE);

        for (int i = 0; i < MAX_CLICKS; i++) {
            cookie.click(player);
        }

        assertFalse(cookie.isOwned());
        assertTrue(cookie.getPowerUps().isEmpty());
        assertEquals("$1 every click", cookie.describeEarnings());
    }

    @Test
    void aCookieBoughtAgainAfterWearingOutStartsWithNoPowerUps() {
        buyCookie();
        buyPowerUp(DOUBLE);
        for (int i = 0; i < MAX_CLICKS; i++) {
            cookie.click(player);
        }

        buyCookie();

        assertTrue(cookie.canTakePowerUp());
        assertEquals(1, earnFromOneClick());
    }

    @Test
    void switchingAwayKeepsThePowerUps() {
        buyCookie();
        buyPowerUp(DOUBLE);

        cookie.deselect();
        cookie.select();

        assertEquals(List.of(DOUBLE), cookie.getPowerUps());
        assertEquals(2, earnFromOneClick());
    }

    @Test
    void changingTheStrategyKeepsThePowerUpsAroundTheNewRule() {
        buyCookie();
        buyPowerUp(DOUBLE);

        cookie.setStrategy(new OatmealRaisinCookieStrategy());

        assertEquals("$2, +$10 every 10th click, x2", cookie.describeEarnings());
        assertEquals(4, earnFromOneClick());
    }

    @Test
    void aCookieWithoutAClickLimitKeepsItsPowerUps() {
        Cookie normal = new Cookie("Normal", new NormalCookieStrategy());
        normal.buy(player);
        player.addDollars(DOUBLE.getPrice());
        normal.buyPowerUp(DOUBLE, player);

        for (int i = 0; i < 1_000; i++) {
            normal.click(player);
        }

        assertEquals(List.of(DOUBLE), normal.getPowerUps());
    }

    @Test
    void thePowerUpListCannotBeChangedFromOutside() {
        buyCookie();
        buyPowerUp(BUTTER);

        List<PowerUpType> powerUps = cookie.getPowerUps();

        assertThrows(UnsupportedOperationException.class, () -> powerUps.add(DOUBLE));
    }

}
