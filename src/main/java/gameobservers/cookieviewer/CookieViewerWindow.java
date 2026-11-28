package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.model.Cookie;
import cookieclicker.powerup.PowerUpType;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

class CookieViewerWindow {
    static final String CLICK_BUTTON_NAME = "clickCookie";
    static final String POWER_UP_BUTTON_PREFIX = "powerUp:";

    private static final int CLICK_ICON_SIZE = 180;
    private static final int JAR_ICON_SIZE = 64;
    private static final float DOLLARS_FONT_SIZE = 22f;

    private final Game game;
    private final JFrame frame = new JFrame("Cookie Clicker");
    private final JLabel dollarsLabel = new JLabel("", SwingConstants.CENTER);
    private final JButton clickButton = new JButton();
    private final Map<Cookie, Icon> clickIcons = new HashMap<>();
    private final Map<Cookie, JButton> jarButtons = new LinkedHashMap<>();
    private final Map<PowerUpType, JButton> powerUpButtons = new EnumMap<>(PowerUpType.class);
    private final JLabel powerUpSlotsLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextArea log = new JTextArea();

    CookieViewerWindow(Game game) {
        this.game = game;

        dollarsLabel.setFont(dollarsLabel.getFont().deriveFont(Font.BOLD, DOLLARS_FONT_SIZE));
        dollarsLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        clickButton.setName(CLICK_BUTTON_NAME);
        clickButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        clickButton.setHorizontalTextPosition(SwingConstants.CENTER);
        clickButton.addActionListener(e -> game.clickCurrentCookie());

        JPanel jarPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        jarPanel.setBorder(BorderFactory.createTitledBorder("Cookie Jar"));
        for (Cookie cookie : game.getCookies()) {
            clickIcons.put(cookie, loadIcon(cookie.getName(), CLICK_ICON_SIZE));
            JButton button = new JButton(loadIcon(cookie.getName(), JAR_ICON_SIZE));
            button.setName(cookie.getName());
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.addActionListener(e -> jarButtonPressed(cookie));
            jarButtons.put(cookie, button);
            jarPanel.add(button);
        }

        JPanel powerUpPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        powerUpPanel.setBorder(BorderFactory.createTitledBorder("Power-ups"));
        powerUpPanel.add(powerUpSlotsLabel);
        for (PowerUpType powerUp : PowerUpType.values()) {
            JButton button = new JButton();
            button.setName(POWER_UP_BUTTON_PREFIX + powerUp.name());
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.addActionListener(e -> {
                Cookie current = game.getCurrentCookie();
                if (current != null) {
                    game.buyPowerUp(current, powerUp);
                }
            });
            powerUpButtons.put(powerUp, button);
            powerUpPanel.add(button);
        }

        log.setEditable(false);
        JScrollPane logScroll = new JScrollPane(log);
        logScroll.setPreferredSize(new Dimension(0, 110));

        frame.setLayout(new BorderLayout());
        frame.add(dollarsLabel, BorderLayout.NORTH);
        frame.add(clickButton, BorderLayout.CENTER);
        frame.add(jarPanel, BorderLayout.EAST);
        frame.add(powerUpPanel, BorderLayout.WEST);
        frame.add(logScroll, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(980, 600);
        frame.setLocationRelativeTo(null);

        render(game.getPlayer().getDollars());
        frame.setVisible(true);
    }

    void show(int dollars, String message) {
        render(dollars);
        log.append(message + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    private void jarButtonPressed(Cookie cookie) {
        if (cookie.isOwned()) {
            game.selectCookie(cookie);
        } else {
            game.buyCookie(cookie);
        }
    }

    private void render(int dollars) {
        dollarsLabel.setText("Dollars: " + dollars);

        Cookie current = game.getCurrentCookie();
        clickButton.setEnabled(current != null);
        clickButton.setText(current == null ? "No cookies" : current.getName());
        clickButton.setIcon(current == null ? null : clickIcons.get(current));

        jarButtons.forEach((cookie, button) -> {
            boolean canAfford = dollars >= cookie.getPrice();
            button.setText(jarText(cookie, canAfford));
            button.setEnabled(cookie.isOwned() || canAfford);
        });

        boolean hasRoom = current != null && current.canTakePowerUp();
        powerUpSlotsLabel.setText(current == null ? "No cookie in use"
                : current.getName() + ": " + current.getPowerUps().size() + "/" + Cookie.MAX_POWER_UPS + " used");
        powerUpButtons.forEach((powerUp, button) -> {
            button.setText("<html><b>" + powerUp.getDisplayName() + "</b><br>$" + powerUp.getPrice()
                    + "<br><small>" + powerUp.describeEffect() + "</small></html>");
            button.setEnabled(hasRoom && dollars >= powerUp.getPrice());
        });
    }

    private static String jarText(Cookie cookie, boolean canAfford) {
        String status;
        if (cookie.isActive()) {
            status = "In use";
        } else if (cookie.isOwned()) {
            status = "Click to use";
        } else if (canAfford) {
            status = "Buy for $" + cookie.getPrice();
        } else {
            status = "Locked: $" + cookie.getPrice();
        }
        String wear;
        if (!cookie.hasClickLimit()) {
            wear = "Never wears out";
        } else if (cookie.isOwned()) {
            wear = cookie.getClicksLeft() + " clicks left"
                    + (cookie.getPowerUps().isEmpty() ? "" : ", then its power-ups are lost");
        } else {
            wear = "Lasts " + cookie.getMaxClicks() + " clicks";
        }
        return "<html><b>" + cookie.getName() + "</b><br>" + status
                + "<br><small>" + cookie.describeEarnings() + "<br>" + wear + "</small></html>";
    }

    // "Chocolate Chip" loads /icons/chocolate-chip.png. A cookie with no image just gets text.
    private static Icon loadIcon(String cookieName, int size) {
        String path = "/icons/" + cookieName.toLowerCase().replace(' ', '-') + ".png";
        URL url = CookieViewerWindow.class.getResource(path);
        if (url == null) {
            return null;
        }
        Image image = new ImageIcon(url).getImage();
        return new ImageIcon(image.getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }
}
