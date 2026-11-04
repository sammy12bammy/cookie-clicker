package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.model.Cookie;
import cookieclicker.observer.EventBus;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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
    void windowHasAButtonForEachCookie() throws Exception {
        newGame();

        List<String> names = find(JButton.class).stream().map(JButton::getText).toList();

        assertEquals(List.of("Normal", "Chocolate Chip", "Oatmeal Raisin", "Sugar"), names);
    }

    @Test
    void everyDefaultCookieHasAnIcon() throws Exception {
        newGame();

        for (JButton button : find(JButton.class)) {
            assertNotNull(button.getIcon(), button.getText() + " has no icon");
        }
    }

    @Test
    void cookieWithNoImageStillGetsATextButton() throws Exception {
        new Game.GameBuilder()
                .withCookie(new Cookie("Mystery", new NormalCookieStrategy()))
                .withObserversFoundViaSPI()
                .build();
        flushEventQueue();

        JButton button = find(JButton.class).getFirst();
        assertEquals("Mystery", button.getText());
        assertNull(button.getIcon());
    }

    @Test
    void pressingAButtonClicksThatCookie() throws Exception {
        Game game = newGame();
        JButton sugar = find(JButton.class).stream()
                .filter(b -> b.getText().equals("Sugar")).findFirst().orElseThrow();

        SwingUtilities.invokeAndWait(sugar::doClick);
        flushEventQueue();

        assertEquals(3, game.getPlayer().getDollars());
        assertEquals("Dollars: 3", find(JLabel.class).getFirst().getText());
        assertEquals("Clicked Sugar cookie\nDollars: 3\n", find(JTextArea.class).getFirst().getText());
    }

    // Turn off @Disabled to play by hand. The test keeps running until you close the window.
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
