package cookieclicker.model;

import java.util.List;

// Every cookie in the game, cheapest first.
public class CookieJar {

    private final List<Cookie> cookies;

    public CookieJar(List<Cookie> cookies) {
        this.cookies = List.copyOf(cookies);
    }

    public List<Cookie> getCookies() {
        return cookies;
    }

    public boolean contains(Cookie cookie) {
        return cookies.contains(cookie);
    }

}
