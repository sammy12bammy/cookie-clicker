package cookieclicker.factory;

import cookieclicker.model.Cookie;

// Every kind of cookie in the game, in jar order, with its price and how many clicks it lasts.
// What each click earns is the job of the cookie's strategy, which CookieFactory picks.
public enum CookieType {

    NORMAL("Normal", 0, Cookie.UNLIMITED),
    OATMEAL_RAISIN("Oatmeal Raisin", 25, 100),
    CHOCOLATE_CHIP("Chocolate Chip", 100, 150),
    SUGAR("Sugar", 500, 200);

    private final String displayName;
    private final int price;
    private final int maxClicks;

    CookieType(String displayName, int price, int maxClicks) {
        this.displayName = displayName;
        this.price = price;
        this.maxClicks = maxClicks;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPrice() {
        return price;
    }

    public int getMaxClicks() {
        return maxClicks;
    }
}
