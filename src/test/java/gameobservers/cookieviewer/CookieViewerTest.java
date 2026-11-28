package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.model.Cookie;
import cookieclicker.observer.EventBus;
import cookieclicker.powerup.PowerUpType;
import cookieclicker.strategy.NormalCookieStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class CookieViewerTest {

    private static final String TITLE = "Cookie Clicker";

    @BeforeEach
    void setUp() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "The viewer opens a JFrame");
        EventBus.getInstance().detachAll();
    }

    @AfterEach
    void tearDown() {
        EventBus.getInstance().detachAll();
        Arrays.stream(Window.getWindows())
                .filter(w -> w instanceof JFrame f && TITLE.equals(f.getTitle()))
                .forEach(Window::dispose);
    }

    private static Game newGame() throws Exception {
        Game game = new Game.GameBuilder().withDefaultCookies().withObserversFoundViaSPI().build();
        flushEventQueue();
        return game;
    }

    @Test
    void jarHasAButtonForEachCookieInUnlockOrder() throws Exception {
        newGame();

        List<String> names = cookieButtons().stream()
                .map(JButton::getName)
                .filter(name -> !CookieViewerWindow.CLICK_BUTTON_NAME.equals(name))
                .toList();

        assertEquals(List.of("Normal", "Oatmeal Raisin", "Chocolate Chip", "Sugar"), names);
    }

    @Test
    void everyDefaultCookieHasAnIcon() throws Exception {
        newGame();

        for (JButton button : cookieButtons()) {
            assertNotNull(button.getIcon(), button.getName() + " has no icon");
        }
    }

    @Test
    void powerUpsStartLockedUntilThePlayerCanAffordThem() throws Exception {
        Game game = newGame();

        assertFalse(powerUpButton(PowerUpType.EXTRA_BUTTER).isEnabled());
        assertTrue(powerUpButton(PowerUpType.EXTRA_BUTTER).getText().contains("$30"));

        game.getPlayer().addDollars(PowerUpType.EXTRA_BUTTER.getPrice() - 1);
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        assertTrue(powerUpButton(PowerUpType.EXTRA_BUTTER).isEnabled());
        assertFalse(powerUpButton(PowerUpType.DOUBLE_BAKE).isEnabled());
    }

    @Test
    void buyingAPowerUpAppliesItToTheCookieInUse() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(PowerUpType.EXTRA_BUTTER.getPrice() - 1);
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        press(powerUpButton(PowerUpType.EXTRA_BUTTER));

        assertEquals(List.of(PowerUpType.EXTRA_BUTTER), game.getCurrentCookie().getPowerUps());
        assertTrue(button("Normal").getText().contains("$1 every click, +$1"));
        assertTrue(find(JLabel.class).stream().anyMatch(l -> l.getText().equals("Normal: 1/3 used")));

        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));
        assertEquals(2, game.getPlayer().getDollars());
    }

    @Test
    void powerUpButtonsTurnOffOnceTheCookieIsFull() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(10 * PowerUpType.EXTRA_BUTTER.getPrice() - 1);
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));
        for (int i = 0; i < Cookie.MAX_POWER_UPS; i++) {
            press(powerUpButton(PowerUpType.EXTRA_BUTTER));
        }

        assertEquals(Cookie.MAX_POWER_UPS, game.getCurrentCookie().getPowerUps().size());
        assertFalse(powerUpButton(PowerUpType.EXTRA_BUTTER).isEnabled());
    }

    @Test
    void cookieWithNoImageStillGetsATextButton() throws Exception {
        new Game.GameBuilder()
                .withCookie(new Cookie("Mystery", new NormalCookieStrategy()))
                .withObserversFoundViaSPI()
                .build();
        flushEventQueue();

        JButton clickButton = button(CookieViewerWindow.CLICK_BUTTON_NAME);
        assertEquals("Mystery", clickButton.getText());
        assertNull(clickButton.getIcon());
    }

    @Test
    void gameStartsWithNormalInUseAndTheRestUnavailable() throws Exception {
        newGame();

        assertEquals("Normal", button(CookieViewerWindow.CLICK_BUTTON_NAME).getText());
        assertTrue(button("Normal").isEnabled());
        assertTrue(button("Normal").getText().contains("In use"));
        assertFalse(button("Oatmeal Raisin").isEnabled());
        assertTrue(button("Oatmeal Raisin").getText().contains("Locked: $25"));
        assertFalse(button("Chocolate Chip").isEnabled());
        assertTrue(button("Chocolate Chip").getText().contains("Locked: $100"));
        assertFalse(button("Sugar").isEnabled());
        assertTrue(button("Sugar").getText().contains("Locked: $500"));
    }

    @Test
    void pressingTheBigCookieClicksTheCurrentCookie() throws Exception {
        Game game = newGame();

        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        assertEquals(1, game.getPlayer().getDollars());
        assertEquals("Dollars: 1", find(JLabel.class).getFirst().getText());
        assertEquals("Clicked Normal cookie (+$1)\nDollars: 1\n", find(JTextArea.class).getFirst().getText());
    }

    @Test
    void everyCookieThePlayerCanAffordUnlocksAtOnce() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(99);

        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        assertTrue(button("Oatmeal Raisin").isEnabled());
        assertTrue(button("Oatmeal Raisin").getText().contains("Buy for $25"));
        assertTrue(button("Chocolate Chip").isEnabled());
        assertTrue(button("Chocolate Chip").getText().contains("Buy for $100"));
        assertFalse(button("Sugar").isEnabled());
        assertTrue(button("Sugar").getText().contains("Locked: $500"));

        press(button("Chocolate Chip"));

        assertEquals("Chocolate Chip", button(CookieViewerWindow.CLICK_BUTTON_NAME).getText());
        assertFalse(button("Oatmeal Raisin").isEnabled());
        assertTrue(button("Oatmeal Raisin").getText().contains("Locked: $25"));
    }

    @Test
    void aCookieCanBeBoughtOnceThePlayerCanAffordIt() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(24);

        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));
        assertTrue(button("Oatmeal Raisin").isEnabled());

        press(button("Oatmeal Raisin"));

        assertEquals(0, game.getPlayer().getDollars());
        assertEquals("Oatmeal Raisin", button(CookieViewerWindow.CLICK_BUTTON_NAME).getText());
        assertTrue(button("Oatmeal Raisin").getText().contains("In use"));
        assertTrue(button("Normal").getText().contains("Click to use"));
        assertTrue(button("Chocolate Chip").getText().contains("Locked: $100"));

        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));
        assertEquals(2, game.getPlayer().getDollars());
    }

    @Test
    void anOwnedCookieCanBeChosenAgainFromTheJar() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(24);
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));
        press(button("Oatmeal Raisin"));

        press(button("Normal"));

        assertEquals("Normal", button(CookieViewerWindow.CLICK_BUTTON_NAME).getText());
        assertEquals("Normal", game.getCurrentCookie().getName());
    }

    @Test
    void jarShowsHowLongEachCookieLasts() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(24);
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        assertTrue(button("Normal").getText().contains("Never wears out"));
        assertTrue(button("Oatmeal Raisin").getText().contains("Lasts 100 clicks"));

        press(button("Oatmeal Raisin"));
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        assertTrue(button("Oatmeal Raisin").getText().contains("99 clicks left"));
    }

    @Test
    void aWornOutCookieGoesBackToTheJarAndNormalTakesOver() throws Exception {
        Game game = newGame();
        game.getPlayer().addDollars(25);
        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));
        press(button("Oatmeal Raisin"));
        for (int i = 0; i < 99; i++) {
            game.clickCurrentCookie();
        }

        press(button(CookieViewerWindow.CLICK_BUTTON_NAME));

        assertFalse(game.getCookies().get(1).isOwned());
        assertEquals("Normal", button(CookieViewerWindow.CLICK_BUTTON_NAME).getText());
        assertTrue(button("Oatmeal Raisin").getText().contains("Buy for $25"));
        assertTrue(find(JTextArea.class).getFirst().getText()
                .contains("Oatmeal Raisin cookie wore out. Buy it again to keep using it"));
    }

    // Turn off @Disabled to play by hand
    @Disabled("Waits for a person to close the window")
    @Test
    void playByHand() throws Exception {
        newGame();
        Window window = Arrays.stream(Window.getWindows())
                .filter(w -> w instanceof JFrame f && f.isDisplayable() && TITLE.equals(f.getTitle()))
                .findFirst().orElseThrow();
        while (window.isDisplayable()) {
            Thread.sleep(200);
        }
    }

    private static JButton button(String name) {
        return find(JButton.class).stream().filter(b -> name.equals(b.getName())).findFirst().orElseThrow();
    }

    private static JButton powerUpButton(PowerUpType powerUp) {
        return button(CookieViewerWindow.POWER_UP_BUTTON_PREFIX + powerUp.name());
    }

    private static List<JButton> cookieButtons() {
        return find(JButton.class).stream()
                .filter(b -> !b.getName().startsWith(CookieViewerWindow.POWER_UP_BUTTON_PREFIX))
                .toList();
    }

    private static void press(JButton button) throws Exception {
        SwingUtilities.invokeAndWait(button::doClick);
        flushEventQueue();
    }

    private static void flushEventQueue() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
        });
    }

    private static <T extends Component> List<T> find(Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Window window : Window.getWindows()) {
            if (window instanceof JFrame frame && frame.isDisplayable() && TITLE.equals(frame.getTitle())) {
                collect(frame, type, found);
            }
        }
        return found;
    }

    private static <T extends Component> void collect(Container container, Class<T> type, List<T> found) {
        for (Component child : container.getComponents()) {
            if (type.isInstance(child)) {
                found.add(type.cast(child));
            }
            if (child instanceof Container nested) {
                collect(nested, type, found);
            }
        }
    }
}
