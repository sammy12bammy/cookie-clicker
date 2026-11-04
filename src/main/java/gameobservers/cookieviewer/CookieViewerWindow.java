package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.model.Cookie;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

class CookieViewerWindow {
    private static final int ICON_SIZE = 96;

    private final JFrame frame = new JFrame("Cookie Clicker");
    private final JLabel dollarsLabel = new JLabel();
    private final JTextArea log = new JTextArea();

    CookieViewerWindow(Game game) {
        dollarsLabel.setText("Dollars: " + game.getPlayer().getDollars());

        JPanel cookiePanel = new JPanel(new GridLayout(0, 2, 8, 8));
        for (Cookie cookie : game.getCookies()) {
            JButton button = new JButton(cookie.getName(), loadIcon(cookie.getName()));
            button.setVerticalTextPosition(SwingConstants.BOTTOM);
            button.setHorizontalTextPosition(SwingConstants.CENTER);
            button.addActionListener(e -> game.clickCookie(cookie));
            cookiePanel.add(button);
        }

        log.setEditable(false);
        JScrollPane logScroll = new JScrollPane(log);
        logScroll.setPreferredSize(new Dimension(0, 150));

        frame.setLayout(new BorderLayout());
        frame.add(dollarsLabel, BorderLayout.NORTH);
        frame.add(cookiePanel, BorderLayout.CENTER);
        frame.add(logScroll, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(500, 520);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // "Chocolate Chip" loads /icons/chocolate-chip.png. A cookie with no image just gets a text button.
    private static Icon loadIcon(String cookieName) {
        String path = "/icons/" + cookieName.toLowerCase().replace(' ', '-') + ".png";
        URL url = CookieViewerWindow.class.getResource(path);
        if (url == null) {
            return null;
        }
        Image image = new ImageIcon(url).getImage();
        return new ImageIcon(image.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_SMOOTH));
    }

    void show(int dollars, String message) {
        dollarsLabel.setText("Dollars: " + dollars);
        log.append(message + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }
}
