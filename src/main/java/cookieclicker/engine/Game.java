package cookieclicker.engine;

import cookieclicker.model.Cookie;
import cookieclicker.model.CookieJar;
import cookieclicker.model.Player;
import cookieclicker.observer.EventBus;
import cookieclicker.observer.IGameObserver;
import cookieclicker.strategy.ChocolateChipCookieStrategy;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.SugarCookieStrategy;

import java.util.ArrayList;
import java.util.List;

public class Game {

    private final Player player;
    private final CookieJar cookieJar;

    public Game(Player player) {
        this(player, List.of());
    }

    public Game(Player player, List<Cookie> cookies) {
        this.player = player;
        this.cookieJar = new CookieJar(cookies);
    }

    public Player getPlayer() {
        return player;
    }

    public List<Cookie> getCookies() {
        return cookieJar.getCookies();
    }

    // Ownership lives in each cookie's state, so the jar works these out rather than storing them.
    public List<Cookie> getOwnedCookies() {
        return cookieJar.getOwnedCookies();
    }

    public Cookie getCurrentCookie() {
        return cookieJar.getCurrentCookie();
    }

    // Returns false when the cookie is not in the jar or is not the active cookie.
    public boolean clickCookie(Cookie cookie) {
        return cookieJar.click(cookie, player);
    }

    public void clickCurrentCookie() {
        Cookie current = getCurrentCookie();
        if (current == null) {
            throw new IllegalStateException("The player has no current cookie");
        }
        clickCookie(current);
    }

    // Any cookie in the jar can be bought once the player has enough dollars for it. Returns false and
    // changes nothing when they cannot afford it or already own it. The new cookie becomes the current one.
    public boolean buyCookie(Cookie cookie) {
        return cookieJar.buy(cookie, player);
    }

    // Returns false and changes nothing when the player does not own the cookie.
    public boolean selectCookie(Cookie cookie) {
        return cookieJar.select(cookie);
    }

    public void changeStrategy(Cookie cookie, CookieStrategy strategy) {
        cookie.setStrategy(strategy);
    }

    public static class GameBuilder {

        private static final int OATMEAL_RAISIN_PRICE = 25;
        private static final int CHOCOLATE_CHIP_PRICE = 100;
        private static final int SUGAR_PRICE = 500;

        private static final int OATMEAL_RAISIN_MAX_CLICKS = 100;
        private static final int CHOCOLATE_CHIP_MAX_CLICKS = 150;
        private static final int SUGAR_MAX_CLICKS = 200;

        private Player player;
        private final List<Cookie> cookies = new ArrayList<>();
        private final List<IGameObserver> observers = new ArrayList<>();
        private EventBus eventBus;
        private boolean observable;
        private boolean observersFoundViaSPI;

        public GameBuilder withPlayer(Player player) {
            this.player = player;
            return this;
        }

        public GameBuilder withCookie(Cookie cookie) {
            cookies.add(cookie);
            return this;
        }

        public GameBuilder withDefaultCookies() {
            return withCookie(new Cookie("Normal", new NormalCookieStrategy()))
                    .withCookie(new Cookie("Oatmeal Raisin", new OatmealRaisinCookieStrategy(),
                            OATMEAL_RAISIN_PRICE, OATMEAL_RAISIN_MAX_CLICKS))
                    .withCookie(new Cookie("Chocolate Chip", new ChocolateChipCookieStrategy(),
                            CHOCOLATE_CHIP_PRICE, CHOCOLATE_CHIP_MAX_CLICKS))
                    .withCookie(new Cookie("Sugar", new SugarCookieStrategy(), SUGAR_PRICE, SUGAR_MAX_CLICKS));
        }

        public GameBuilder observable() {
            this.observable = true;
            return this;
        }

        public GameBuilder withEventBus(EventBus eventBus) {
            this.eventBus = eventBus;
            return observable();
        }

        public GameBuilder withObserver(IGameObserver observer) {
            observers.add(observer);
            return observable();
        }

        public GameBuilder withObserversFoundViaSPI() {
            this.observersFoundViaSPI = true;
            return observable();
        }

        public Game build() {
            Player gamePlayer = (player != null) ? player : new Player();
            if (!observable) {
                return new Game(gamePlayer, cookies);
            }

            EventBus bus = (eventBus != null) ? eventBus : EventBus.getInstance();
            ObservableGame game = new ObservableGame(gamePlayer, bus, cookies);
            observers.forEach(game::attach);
            if (observersFoundViaSPI) {
                game.attachObserversFoundViaSPI();
            }
            return game;
        }

    }

}
