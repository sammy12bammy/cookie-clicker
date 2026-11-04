package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.model.Cookie;
import cookieclicker.model.Player;
import cookieclicker.observer.IGameObserver;

import javax.swing.SwingUtilities;
import java.util.List;

class CookieObserver implements IGameObserver {
    private final Game game;
    private CookieViewerWindow window;

    CookieObserver(Game game) {
        this.game = game;
        SwingUtilities.invokeLater(this::getWindow);   // open now, the player needs the buttons to start
    }

    @Override
    public void update(String eventDescription) {
        Player player = game.getPlayer();
        int dollars = player.getDollars();
        Cookie current = player.getCurrentCookie();
        List<Cookie> owned = player.getOwnedCookies();
        SwingUtilities.invokeLater(() -> getWindow().show(dollars, current, owned, eventDescription));
    }

    private CookieViewerWindow getWindow() {
        if (window == null) {
            window = new CookieViewerWindow(game);
        }
        return window;
    }
}
