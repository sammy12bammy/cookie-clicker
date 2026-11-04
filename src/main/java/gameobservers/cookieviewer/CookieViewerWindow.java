package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.model.Cookie;
import cookieclicker.model.Player;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class CookieViewerWindow {
    static final String CLICK_BUTTON_NAME = "clickCookie";

    private static final int CLICK_ICON_SIZE = 180;
    private static final int JAR_ICON_SIZE = 64;
    private static final float DOLLARS_FONT_SIZE = 22f;

    private final Game game;
    private final JFrame frame = new JFrame("Cookie Clicker");
    private final JLabel dollarsLabel = new JLabel("", SwingConstants.CENTER);
    private final JButton clickButton = new JButton();
    private final Map<Cookie, Icon> clickIcons = new HashMap<>();
    private final Map<Cookie, JButton> jarButtons = new LinkedHashMap<>();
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

        log.setEditable(false);
        JScrollPane logScroll = new JScrollPane(log);
        logScroll.setPreferredSize(new Dimension(0, 110));

        frame.setLayout(new BorderLayout());
        frame.add(dollarsLabel, BorderLayout.NORTH);
        frame.add(clickButton, BorderLayout.CENTER);
        frame.add(jarPanel, BorderLayout.EAST);
        frame.add(logScroll, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(680, 560);
        frame.setLocationRelativeTo(null);

        Player player = game.getPlayer();
        render(player.getDollars(), player.getCurrentCookie(), player.getOwnedCookies());
        frame.setVisible(true);
    }

    void show(int dollars, Cookie current, List<Cookie> owned, String message) {
        render(dollars, current, owned);
        log.append(message + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    private void jarButtonPressed(Cookie cookie) {
        if (game.getPlayer().owns(cookie)) {
            game.selectCookie(cookie);
        } else {
            game.buyCookie(cookie);
        }
    }

    private void render(int dollars, Cookie current, List<Cookie> owned) {
        dollarsLabel.setText("Dollars: " + dollars);

        clickButton.setEnabled(current != null);
        clickButton.setText(current == null ? "No cookies" : current.getName());
        clickButton.setIcon(current == null ? null : clickIcons.get(current));

        jarButtons.forEach((cookie, button) -> {
            boolean isOwned = owned.contains(cookie);
            boolean canAfford = dollars >= cookie.getPrice();
            button.setText(jarText(cookie, cookie == current, isOwned, canAfford));
            button.setEnabled(isOwned || canAfford);
        });
    }

    private static String jarText(Cookie cookie, boolean isCurrent, boolean isOwned, boolean canAfford) {
        String status;
        if (isCurrent) {
            status = "In use";
        } else if (isOwned) {
            status = "Click to use";
        } else if (canAfford) {
            status = "Buy for $" + cookie.getPrice();
        } else {
            status = "Locked: $" + cookie.getPrice();
        }
        return "<html>" + cookie.getName() + "<br>" + status + "</html>";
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
