package cookieclicker.strategy;

import cookieclicker.model.Cookie;

// What a strategy knows about the click it is pricing: which click this is for the cookie (1 for the
// first click after buying it) and how many clicks the cookie lasts (Cookie.UNLIMITED if it never wears out).
public record Click(int number, int maxClicks) {

    public boolean isUnlimited() {
        return maxClicks == Cookie.UNLIMITED;
    }
}
