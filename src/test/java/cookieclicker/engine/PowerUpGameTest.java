package cookieclicker.engine;

import cookieclicker.model.Cookie;
import cookieclicker.model.Player;
import cookieclicker.observer.EventBus;
import cookieclicker.observer.EventType;
import cookieclicker.powerup.PowerUpType;
import cookieclicker.strategy.NormalCookieStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PowerUpGameTest {

    private static final PowerUpType BUTTER = PowerUpType.EXTRA_BUTTER;
    private static final int OATMEAL_PRICE = 25;
    private static final int OATMEAL_MAX_CLICKS = 3;

    private Player player;
    private Cookie normal;
    private Cookie oatmeal;
    private List<String> messages;
    private ObservableGame game;

    @BeforeEach
    void setUp() {
        EventBus.getInstance().detachAll();
        player = new Player();
        normal = new Cookie("Normal", new NormalCookieStrategy());
        oatmeal = new Cookie("Oatmeal Raisin", new NormalCookieStrategy(), OATMEAL_PRICE, OATMEAL_MAX_CLICKS);
        game = new ObservableGame(player, EventBus.getInstance(), List.of(normal, oatmeal));
        messages = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        EventBus.getInstance().detachAll();
    }

    @Test
    void buyingAPowerUpForTheCurrentCookieChangesWhatItEarns() {
        player.addDollars(BUTTER.getPrice());

        assertTrue(game.buyPowerUp(normal, BUTTER));
        game.clickCurrentCookie();

        assertEquals(2, player.getDollars());
    }

    @Test
    void aCookieThePlayerDoesNotOwnCannotTakeAPowerUp() {
        player.addDollars(BUTTER.getPrice());

        assertFalse(game.buyPowerUp(oatmeal, BUTTER));

        assertEquals(BUTTER.getPrice(), player.getDollars());
    }

    @Test
    void aCookieFromOutsideTheJarCannotTakeAPowerUpOrChangeStrategy() {
        Cookie stranger = new Cookie("Stranger", new NormalCookieStrategy());
        game.attach(messages::add);
        player.addDollars(BUTTER.getPrice());

        assertFalse(game.buyPowerUp(stranger, BUTTER));
        assertFalse(game.changeStrategy(stranger, new NormalCookieStrategy()));

        assertEquals(BUTTER.getPrice(), player.getDollars());
        assertTrue(messages.isEmpty());
    }

    @Test
    void aWornOutCookieLosesItsPowerUpsAndTheGameFallsBackToNormal() {
        player.addDollars(OATMEAL_PRICE + BUTTER.getPrice());
        game.buyCookie(oatmeal);
        game.buyPowerUp(oatmeal, BUTTER);

        for (int i = 0; i < OATMEAL_MAX_CLICKS; i++) {
            game.clickCurrentCookie();
        }

        assertTrue(oatmeal.getPowerUps().isEmpty());
        assertEquals(normal, game.getCurrentCookie());
    }

    @Test
    void buyingAPowerUpIsAnnounced() {
        game.attach(messages::add);
        player.addDollars(BUTTER.getPrice());

        game.buyPowerUp(normal, BUTTER);

        assertEquals(List.of(
                "Bought Extra Butter for Normal for $30 (now $1 every click, +$1)",
                "Dollars: 0"), messages);
    }

    @Test
    void observersCanListenForPowerUpsOnly() {
        game.attach(messages::add, List.of(EventType.POWER_UP_PURCHASED));
        player.addDollars(BUTTER.getPrice());

        game.buyPowerUp(normal, BUTTER);
        game.clickCurrentCookie();

        assertEquals(List.of("Bought Extra Butter for Normal for $30 (now $1 every click, +$1)"), messages);
    }

    @Test
    void aFailedPowerUpPurchaseIsNotAnnounced() {
        game.attach(messages::add);

        game.buyPowerUp(normal, BUTTER);

        assertTrue(messages.isEmpty());
    }

}
