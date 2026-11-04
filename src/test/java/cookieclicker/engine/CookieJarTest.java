package cookieclicker.engine;

import cookieclicker.model.Cookie;
import cookieclicker.model.Player;
import cookieclicker.observer.EventBus;
import cookieclicker.strategy.ChocolateChipCookieStrategy;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookieJarTest {

    private static final int OATMEAL_PRICE = 25;
    private static final int CHIP_PRICE = 100;

    private Player player;
    private Cookie normal;
    private Cookie oatmeal;
    private Cookie chip;
    private Game game;

    @BeforeEach
    void setUp() {
        EventBus.getInstance().detachAll();
        player = new Player();
        normal = new Cookie("Normal", new NormalCookieStrategy());
        oatmeal = new Cookie("Oatmeal Raisin", new OatmealRaisinCookieStrategy(), OATMEAL_PRICE);
        chip = new Cookie("Chocolate Chip", new ChocolateChipCookieStrategy(), CHIP_PRICE);
        game = new Game(player, List.of(normal, oatmeal, chip));
    }

    @AfterEach
    void tearDown() {
        EventBus.getInstance().detachAll();
    }

    @Test
    void gameStartsWithOnlyTheFirstCookie() {
        assertEquals(List.of(normal), player.getOwnedCookies());
        assertSame(normal, player.getCurrentCookie());
        assertEquals(0, player.getDollars());
    }

    @Test
    void aPlayerWhoAlreadyOwnsCookiesKeepsThem() {
        Player returning = new Player();
        returning.addCookie(oatmeal);
        returning.setCurrentCookie(oatmeal);

        new Game(returning, List.of(normal, oatmeal));

        assertEquals(List.of(oatmeal), returning.getOwnedCookies());
        assertSame(oatmeal, returning.getCurrentCookie());
    }

    @Test
    void gameWithAnEmptyJarLeavesThePlayerWithNoCookie() {
        Player empty = new Player();

        new Game(empty);

        assertTrue(empty.getOwnedCookies().isEmpty());
        assertNull(empty.getCurrentCookie());
    }

    @Test
    void buyingSpendsDollarsAddsTheCookieAndMakesItCurrent() {
        player.addDollars(OATMEAL_PRICE + 1);

        assertTrue(game.buyCookie(oatmeal));

        assertEquals(1, player.getDollars());
        assertEquals(List.of(normal, oatmeal), player.getOwnedCookies());
        assertSame(oatmeal, player.getCurrentCookie());
    }

    @Test
    void buyingWithExactlyEnoughSucceeds() {
        player.addDollars(OATMEAL_PRICE);

        assertTrue(game.buyCookie(oatmeal));
        assertEquals(0, player.getDollars());
    }

    @Test
    void buyingWithoutEnoughDollarsChangesNothing() {
        player.addDollars(OATMEAL_PRICE - 1);

        assertFalse(game.buyCookie(oatmeal));

        assertEquals(OATMEAL_PRICE - 1, player.getDollars());
        assertEquals(List.of(normal), player.getOwnedCookies());
        assertSame(normal, player.getCurrentCookie());
    }

    @Test
    void anExpensiveCookieCanBeBoughtWithoutBuyingTheCheaperOnesFirst() {
        player.addDollars(CHIP_PRICE);

        assertTrue(game.buyCookie(chip));

        assertEquals(0, player.getDollars());
        assertEquals(List.of(normal, chip), player.getOwnedCookies());
        assertSame(chip, player.getCurrentCookie());
    }

    @Test
    void aBoughtCookieCannotBeBoughtAgain() {
        player.addDollars(2 * OATMEAL_PRICE);
        game.buyCookie(oatmeal);

        assertFalse(game.buyCookie(oatmeal));

        assertEquals(OATMEAL_PRICE, player.getDollars());
        assertEquals(List.of(normal, oatmeal), player.getOwnedCookies());
    }

    @Test
    void anOwnedCookieCannotBeBoughtAgain() {
        player.addDollars(OATMEAL_PRICE);

        assertFalse(game.buyCookie(normal));

        assertEquals(OATMEAL_PRICE, player.getDollars());
    }

    @Test
    void aCookieFromOutsideTheJarCannotBeBought() {
        player.addDollars(OATMEAL_PRICE);

        assertFalse(game.buyCookie(new Cookie("Stranger", new NormalCookieStrategy(), 1)));

        assertEquals(OATMEAL_PRICE, player.getDollars());
    }

    @Test
    void selectingAnOwnedCookieMakesItCurrent() {
        player.addDollars(OATMEAL_PRICE);
        game.buyCookie(oatmeal);

        assertTrue(game.selectCookie(normal));

        assertSame(normal, player.getCurrentCookie());
    }

    @Test
    void selectingACookieThePlayerDoesNotOwnChangesNothing() {
        assertFalse(game.selectCookie(oatmeal));

        assertSame(normal, player.getCurrentCookie());
    }

    @Test
    void playerRefusesACurrentCookieItDoesNotOwn() {
        assertThrows(IllegalArgumentException.class, () -> player.setCurrentCookie(oatmeal));
    }

    @Test
    void ownedCookiesCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> player.getOwnedCookies().add(oatmeal));
    }

    @Test
    void clickingUsesTheCurrentCookie() {
        final int NORMAL_DOLLARS = 1;
        final int OATMEAL_DOLLARS = 2;

        game.clickCurrentCookie();
        assertEquals(NORMAL_DOLLARS, player.getDollars());

        player.addDollars(OATMEAL_PRICE - NORMAL_DOLLARS);
        game.buyCookie(oatmeal);
        game.clickCurrentCookie();
        assertEquals(OATMEAL_DOLLARS, player.getDollars());
    }

    @Test
    void clickingWithNoCurrentCookieIsAnError() {
        Game empty = new Game(new Player());

        assertThrows(IllegalStateException.class, empty::clickCurrentCookie);
    }

    @Test
    void defaultCookiesAreListedCheapestFirst() {
        Game built = new Game.GameBuilder().withDefaultCookies().build();

        assertEquals(List.of("Normal", "Oatmeal Raisin", "Chocolate Chip", "Sugar"),
                built.getCookies().stream().map(Cookie::getName).toList());
        assertEquals(List.of(0, 25, 100, 500),
                built.getCookies().stream().map(Cookie::getPrice).toList());
    }

    @Test
    void eachDefaultCookieEarnsMoreThanTheOneBefore() {
        List<Integer> earned = new ArrayList<>();
        for (Cookie cookie : new Game.GameBuilder().withDefaultCookies().build().getCookies()) {
            Player clicker = new Player();
            cookie.doAction(clicker);
            earned.add(clicker.getDollars());
        }

        assertEquals(List.of(1, 2, 4, 8), earned);
    }

    @Test
    void purchaseIsAnnounced() {
        List<String> messages = new ArrayList<>();
        ObservableGame observable = new ObservableGame(player, EventBus.getInstance(), List.of(normal, oatmeal));
        observable.attach(messages::add);
        player.addDollars(OATMEAL_PRICE);

        observable.buyCookie(oatmeal);

        assertEquals(List.of("Bought Oatmeal Raisin for $25", "Dollars: 0", "Current cookie: Oatmeal Raisin"), messages);
    }

    @Test
    void failedPurchaseIsNotAnnounced() {
        List<String> messages = new ArrayList<>();
        ObservableGame observable = new ObservableGame(player, EventBus.getInstance(), List.of(normal, oatmeal));
        observable.attach(messages::add);

        observable.buyCookie(oatmeal);

        assertTrue(messages.isEmpty());
    }

    @Test
    void selectingIsAnnouncedOnlyWhenTheCurrentCookieChanges() {
        List<String> messages = new ArrayList<>();
        ObservableGame observable = new ObservableGame(player, EventBus.getInstance(), List.of(normal, oatmeal));
        player.addDollars(OATMEAL_PRICE);
        observable.buyCookie(oatmeal);
        observable.attach(messages::add);

        observable.selectCookie(oatmeal);
        assertTrue(messages.isEmpty());

        observable.selectCookie(normal);
        assertEquals(List.of("Current cookie: Normal"), messages);
    }

}
