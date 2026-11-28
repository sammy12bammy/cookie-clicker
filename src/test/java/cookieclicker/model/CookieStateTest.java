package cookieclicker.model;

import cookieclicker.factory.CookieFactory;
import cookieclicker.factory.CookieType;
import cookieclicker.strategy.CookieStrategyFactory;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Each state on its own, through the package-private events only CookieJar uses: which events it handles, which it ignores, and where it goes next.
class CookieStateTest {

    private final CookieFactory cookieFactory = new CookieFactory(new CookieStrategyFactory());

    private static final int PRICE = 25;
    private static final int MAX_CLICKS = 3;
    private static final int DOLLARS_PER_CLICK = 2;

    private Player player;
    private Cookie cookie;

    @BeforeEach
    void setUp() {
        player = new Player();
        cookie = new Cookie("Oatmeal Raisin", new OatmealRaisinCookieStrategy(), PRICE, MAX_CLICKS);
    }

    private void buy() {
        player.addDollars(PRICE);
        assertTrue(cookie.buy(player));
        player.subtractDollars(player.getDollars());
    }

    @Test
    void aNewCookieIsUnbought() {
        assertFalse(cookie.isOwned());
        assertFalse(cookie.isActive());
    }

    @Test
    void unboughtIgnoresEverythingButBuy() {
        assertFalse(cookie.select());
        assertFalse(cookie.deselect());
        assertFalse(cookie.click(player));

        assertEquals(0, player.getDollars());
        assertFalse(cookie.isOwned());
    }

    @Test
    void unboughtCannotBeBoughtWithoutEnoughDollars() {
        player.addDollars(PRICE - 1);

        assertFalse(cookie.buy(player));

        assertEquals(PRICE - 1, player.getDollars());
        assertFalse(cookie.isOwned());
    }

    @Test
    void buyingPaysThePriceAndMakesTheCookieActive() {
        player.addDollars(PRICE + 1);

        assertTrue(cookie.buy(player));

        assertEquals(1, player.getDollars());
        assertTrue(cookie.isActive());
        assertEquals(MAX_CLICKS, cookie.getClicksLeft());
    }

    @Test
    void activeIgnoresBuyAndSelect() {
        buy();
        player.addDollars(PRICE);

        assertFalse(cookie.buy(player));
        assertFalse(cookie.select());

        assertEquals(PRICE, player.getDollars());
        assertTrue(cookie.isActive());
    }

    @Test
    void activeClicksEarnThroughTheStrategyAndCountDown() {
        buy();

        assertTrue(cookie.click(player));

        assertEquals(DOLLARS_PER_CLICK, player.getDollars());
        assertEquals(1, cookie.getClicksUsed());
        assertEquals(MAX_CLICKS - 1, cookie.getClicksLeft());
    }

    @Test
    void deselectingMovesActiveToBought() {
        buy();

        assertTrue(cookie.deselect());

        assertTrue(cookie.isOwned());
        assertFalse(cookie.isActive());
    }

    @Test
    void boughtIgnoresEverythingButSelect() {
        buy();
        cookie.deselect();
        player.addDollars(PRICE);

        assertFalse(cookie.buy(player));
        assertFalse(cookie.deselect());
        assertFalse(cookie.click(player));

        assertEquals(PRICE, player.getDollars());
        assertTrue(cookie.select());
        assertTrue(cookie.isActive());
    }

    @Test
    void switchingAwayKeepsTheClickCount() {
        buy();
        cookie.click(player);
        cookie.deselect();
        cookie.select();

        assertEquals(1, cookie.getClicksUsed());
    }

    @Test
    void theLastAllowedClickStillPaysThenTheCookieWearsOut() {
        buy();

        for (int i = 0; i < MAX_CLICKS; i++) {
            assertTrue(cookie.click(player));
        }

        assertEquals(MAX_CLICKS * DOLLARS_PER_CLICK, player.getDollars());
        assertFalse(cookie.isOwned());
        assertFalse(cookie.click(player));
    }

    @Test
    void buyingAWornOutCookieAgainResetsItsClicks() {
        buy();
        for (int i = 0; i < MAX_CLICKS; i++) {
            cookie.click(player);
        }

        buy();

        assertEquals(0, cookie.getClicksUsed());
        assertEquals(MAX_CLICKS, cookie.getClicksLeft());
    }

    @Test
    void aCookieWithoutALimitNeverWearsOut() {
        Cookie normal = cookieFactory.create(CookieType.NORMAL);
        normal.buy(player);

        for (int i = 0; i < 1_000; i++) {
            normal.click(player);
        }

        assertTrue(normal.isActive());
        assertFalse(normal.hasClickLimit());
        assertEquals(Cookie.UNLIMITED, normal.getClicksLeft());
    }

    @Test
    void aClickLimitMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> new Cookie("Broken", new NormalCookieStrategy(), PRICE, 0));
    }

}
