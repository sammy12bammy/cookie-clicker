package cookieclicker.model;

import cookieclicker.powerup.PowerUpType;
import cookieclicker.strategy.CookieStrategy;

import java.util.List;

public class CookieJar {

    private final List<Cookie> cookies;

    public CookieJar(List<Cookie> cookies) {
        this.cookies = List.copyOf(cookies);
        if (!this.cookies.isEmpty() && getOwnedCookies().isEmpty()) {
            this.cookies.getFirst().goToActiveState();
        }
    }

    public List<Cookie> getCookies() {
        return cookies;
    }

    public boolean contains(Cookie cookie) {
        return cookies.contains(cookie);
    }

    public List<Cookie> getOwnedCookies() {
        return cookies.stream().filter(Cookie::isOwned).toList();
    }

    public Cookie getCurrentCookie() {
        return cookies.stream().filter(Cookie::isActive).findFirst().orElse(null);
    }

    public boolean buy(Cookie cookie, Player player) {
        if (!contains(cookie)) {
            return false;
        }
        Cookie previous = getCurrentCookie();
        if (!cookie.buy(player)) {
            return false;
        }
        if (previous != null) {
            previous.deselect();
        }
        return true;
    }

    public boolean select(Cookie cookie) {
        if (!contains(cookie)) {
            return false;
        }
        if (cookie.isActive()) {
            return true;
        }
        Cookie previous = getCurrentCookie();
        if (!cookie.select()) {
            return false;
        }
        if (previous != null) {
            previous.deselect();
        }
        return true;
    }

    public boolean click(Cookie cookie, Player player) {
        if (!contains(cookie)) {
            return false;
        }
        boolean clicked = cookie.click(player);
        if (clicked && !cookie.isOwned() && !cookies.isEmpty()) {
            cookies.getFirst().select();
        }
        return clicked;
    }

    public boolean buyPowerUp(Cookie cookie, PowerUpType powerUp, Player player) {
        return contains(cookie) && cookie.buyPowerUp(powerUp, player);
    }
    public boolean changeStrategy(Cookie cookie, CookieStrategy strategy) {
        if (!contains(cookie)) {
            return false;
        }
        cookie.setStrategy(strategy);
        return true;
    }

}
