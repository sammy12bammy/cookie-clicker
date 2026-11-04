package cookieclicker.model;

import cookieclicker.strategy.CookieStrategy;

import java.util.Objects;

public class Cookie {

    private final String name;
    private final int price;
    private CookieStrategy strategy;

    public Cookie(String name, CookieStrategy strategy) {
        this(name, strategy, 0);
    }

    public Cookie(String name, CookieStrategy strategy, int price) {
        this.name = name;
        this.price = price;
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public void setStrategy(CookieStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public void doAction(Player player) {
        player.beginClick();
        strategy.onClick(player);
    }

}
