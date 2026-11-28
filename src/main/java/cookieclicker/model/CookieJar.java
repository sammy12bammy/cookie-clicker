package cookieclicker.model;

import java.util.List;

// Every cookie in the game, cheapest first. The jar is the only way to buy, select or click a cookie,
// so it can keep its rules: the player starts with the first cookie, only one cookie is active at a time,
// and when the active cookie wears out the player goes back to the first cookie.
public class CookieJar {

    private final List<Cookie> cookies;

    public CookieJar(List<Cookie> cookies) {
        this.cookies = List.copyOf(cookies);
        if (!this.cookies.isEmpty() && getOwnedCookies().isEmpty()) {
            this.cookies.getFirst().goToActiveState();   // the player starts with the first cookie for free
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

    // Returns false and changes nothing when the cookie is not in the jar, is already owned, or the player
    // cannot afford it. The new cookie becomes the only active one.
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

    // Returns false and changes nothing when the cookie is not in the jar or not owned.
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

    // Returns false when the cookie is not in the jar or its state ignores the click (it is not active).
    public boolean click(Cookie cookie, Player player) {
        if (!contains(cookie)) {
            return false;
        }
        boolean clicked = cookie.click(player);
        if (clicked && !cookie.isOwned() && !cookies.isEmpty()) {
            cookies.getFirst().select();   // it just wore out
        }
        return clicked;
    }

}
