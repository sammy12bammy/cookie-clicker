package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.observer.IGameObserver;

import javax.swing.SwingUtilities;

class CookieObserver implements IGameObserver {
    private final Game game;
    private CookieViewerWindow window;

    CookieObserver(Game game) {
        this.game = game;
        SwingUtilities.invokeLater(this::getWindow);   // open now, the player needs the buttons to start
    }

    @Override
    public void update(String eventDescription) {
        int dollars = game.getPlayer().getDollars();
        SwingUtilities.invokeLater(() -> getWindow().show(dollars, eventDescription));
    }

    private CookieViewerWindow getWindow() {
        if (window == null) {
            window = new CookieViewerWindow(game);
        }
        return window;
    }
}
