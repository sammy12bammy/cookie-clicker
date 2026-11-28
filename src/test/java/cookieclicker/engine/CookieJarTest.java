package cookieclicker.engine;

import cookieclicker.factory.CookieFactory;
import cookieclicker.factory.CookieType;
import cookieclicker.model.Cookie;
import cookieclicker.model.Player;
import cookieclicker.observer.EventBus;
import cookieclicker.strategy.ChocolateChipCookieStrategy;
import cookieclicker.strategy.CookieStrategyFactory;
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

// The game's side of the jar: one active cookie at a time, buying, switching and wearing out.
class CookieJarTest {

    private final CookieFactory cookieFactory = new CookieFactory(new CookieStrategyFactory());

    private static final int OATMEAL_PRICE = 25;
    private static final int OATMEAL_MAX_CLICKS = 3;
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
        normal = cookieFactory.create(CookieType.NORMAL);
        oatmeal = new Cookie("Oatmeal Raisin", new OatmealRaisinCookieStrategy(), OATMEAL_PRICE, OATMEAL_MAX_CLICKS);
        chip = new Cookie("Chocolate Chip", new ChocolateChipCookieStrategy(), CHIP_PRICE);
        game = new Game(player, List.of(normal, oatmeal, chip));
    }

    @AfterEach
    void tearDown() {
        EventBus.getInstance().detachAll();
    }

    private void wearOut(Game target) {
        for (int i = 0; i < OATMEAL_MAX_CLICKS; i++) {
            target.clickCurrentCookie();
        }
    }

    @Test
    void gameStartsWithOnlyTheFirstCookie() {
        assertEquals(List.of(normal), game.getOwnedCookies());
        assertSame(normal, game.getCurrentCookie());
        assertEquals(0, player.getDollars());
    }

    @Test
    void cookiesThatAreAlreadyOwnedKeepTheirStates() {
        player.addDollars(OATMEAL_PRICE);
        game.buyCookie(oatmeal);

        Game resumed = new Game(player, List.of(normal, oatmeal));

        assertEquals(List.of(normal, oatmeal), resumed.getOwnedCookies());
        assertSame(oatmeal, resumed.getCurrentCookie());
    }

    @Test
    void gameWithAnEmptyJarHasNoCookie() {
        Game empty = new Game(new Player());

        assertTrue(empty.getOwnedCookies().isEmpty());
        assertNull(empty.getCurrentCookie());
    }

    @Test
    void buyingSpendsDollarsAndMakesTheNewCookieTheOnlyActiveOne() {
        player.addDollars(OATMEAL_PRICE + 1);

        assertTrue(game.buyCookie(oatmeal));

        assertEquals(1, player.getDollars());
        assertEquals(List.of(normal, oatmeal), game.getOwnedCookies());
        assertSame(oatmeal, game.getCurrentCookie());
        assertFalse(normal.isActive());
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
        assertEquals(List.of(normal), game.getOwnedCookies());
        assertSame(normal, game.getCurrentCookie());
    }

    @Test
    void anExpensiveCookieCanBeBoughtWithoutBuyingTheCheaperOnesFirst() {
        player.addDollars(CHIP_PRICE);

        assertTrue(game.buyCookie(chip));

        assertEquals(0, player.getDollars());
        assertEquals(List.of(normal, chip), game.getOwnedCookies());
        assertSame(chip, game.getCurrentCookie());
    }

    @Test
    void aBoughtCookieCannotBeBoughtAgain() {
        player.addDollars(2 * OATMEAL_PRICE);
        game.buyCookie(oatmeal);

        assertFalse(game.buyCookie(oatmeal));

        assertEquals(OATMEAL_PRICE, player.getDollars());
        assertEquals(List.of(normal, oatmeal), game.getOwnedCookies());
    }

    @Test
    void aCookieFromOutsideTheJarCannotBeBoughtOrSelected() {
        player.addDollars(OATMEAL_PRICE);
        Cookie stranger = new Cookie("Stranger", new NormalCookieStrategy(), 1);

        assertFalse(game.buyCookie(stranger));
        assertFalse(game.selectCookie(stranger));

        assertEquals(OATMEAL_PRICE, player.getDollars());
    }

    @Test
    void selectingAnOwnedCookieMakesItTheOnlyActiveOne() {
        player.addDollars(OATMEAL_PRICE);
        game.buyCookie(oatmeal);

        assertTrue(game.selectCookie(normal));

        assertSame(normal, game.getCurrentCookie());
        assertFalse(oatmeal.isActive());
        assertTrue(oatmeal.isOwned());
    }

    @Test
    void selectingTheCurrentCookieChangesNothing() {
        assertTrue(game.selectCookie(normal));

        assertSame(normal, game.getCurrentCookie());
    }

    @Test
    void selectingACookieThePlayerDoesNotOwnChangesNothing() {
        assertFalse(game.selectCookie(oatmeal));

        assertSame(normal, game.getCurrentCookie());
    }

    @Test
    void ownedCookiesCannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> game.getOwnedCookies().add(oatmeal));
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
    void clickingACookieThatIsNotActiveDoesNothing() {
        assertFalse(game.clickCookie(oatmeal));

        assertEquals(0, player.getDollars());
    }

    @Test
    void clickingWithNoCurrentCookieIsAnError() {
        Game empty = new Game(new Player());

        assertThrows(IllegalStateException.class, empty::clickCurrentCookie);
    }

    @Test
    void whenTheCurrentCookieWearsOutThePlayerFallsBackToTheFirstCookie() {
        player.addDollars(OATMEAL_PRICE);
        game.buyCookie(oatmeal);

        wearOut(game);

        assertFalse(oatmeal.isOwned());
        assertEquals(List.of(normal), game.getOwnedCookies());
        assertSame(normal, game.getCurrentCookie());
    }

    @Test
    void aWornOutCookieCanBeBoughtAgain() {
        player.addDollars(OATMEAL_PRICE);
        game.buyCookie(oatmeal);
        wearOut(game);
        player.addDollars(OATMEAL_PRICE);

        assertTrue(game.buyCookie(oatmeal));

        assertSame(oatmeal, game.getCurrentCookie());
        assertEquals(OATMEAL_MAX_CLICKS, oatmeal.getClicksLeft());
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
    void betterDefaultCookiesLastLongerButNormalNeverWearsOut() {
        Game built = new Game.GameBuilder().withDefaultCookies().build();

        assertEquals(List.of(Cookie.UNLIMITED, 100, 150, 200),
                built.getCookies().stream().map(Cookie::getMaxClicks).toList());
    }

    @Test
    void eachDefaultCookieHasItsOwnClickRule() {
        Game built = new Game.GameBuilder().withDefaultCookies().build();

        assertEquals(List.of(
                        "$1 every click",
                        "$2, +$10 every 10th click",
                        "$4, 20% chance of $20",
                        "$16 for half its clicks, then $4"),
                built.getCookies().stream().map(Cookie::describeEarnings).toList());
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

    @Test
    void wearingOutIsAnnounced() {
        List<String> messages = new ArrayList<>();
        ObservableGame observable = new ObservableGame(player, EventBus.getInstance(), List.of(normal, oatmeal));
        player.addDollars(OATMEAL_PRICE);
        observable.buyCookie(oatmeal);
        for (int i = 0; i < OATMEAL_MAX_CLICKS - 1; i++) {
            observable.clickCurrentCookie();
        }
        observable.attach(messages::add);

        observable.clickCurrentCookie();

        assertEquals(List.of(
                "Clicked Oatmeal Raisin cookie (+$2)",
                "Dollars: " + (OATMEAL_MAX_CLICKS * 2),
                "Oatmeal Raisin cookie wore out. Buy it again to keep using it",
                "Current cookie: Normal"), messages);
    }

    @Test
    void ignoredClickIsNotAnnounced() {
        List<String> messages = new ArrayList<>();
        ObservableGame observable = new ObservableGame(player, EventBus.getInstance(), List.of(normal, oatmeal));
        observable.attach(messages::add);

        observable.clickCookie(oatmeal);

        assertTrue(messages.isEmpty());
    }

}
