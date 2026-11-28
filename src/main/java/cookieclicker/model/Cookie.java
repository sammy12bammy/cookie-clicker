package cookieclicker.model;

import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;

import java.util.Objects;

// The context for both patterns: the strategy decides what a click earns, and the current state decides
// what the cookie can do right now (be bought, be selected, or be clicked).
//
// Only reading methods are public. The events and the methods the states use are package-private, so
// code outside this package goes through CookieJar and cannot skip the state machine.
public class Cookie {

    public static final int UNLIMITED = -1;

    private final String name;
    private final int price;
    private final int maxClicks;
    private CookieStrategy strategy;

    private final CookieState unboughtState = new UnboughtState(this);
    private final CookieState boughtState = new BoughtState(this);
    private final CookieState activeState = new ActiveState(this);
    private CookieState state = unboughtState;
    private int clicksUsed;

    public Cookie(String name, CookieStrategy strategy) {
        this(name, strategy, 0);
    }

    public Cookie(String name, CookieStrategy strategy, int price) {
        this(name, strategy, price, UNLIMITED);
    }

    public Cookie(String name, CookieStrategy strategy, int price, int maxClicks) {
        if (maxClicks != UNLIMITED && maxClicks <= 0) {
            throw new IllegalArgumentException("maxClicks must be positive or UNLIMITED: " + maxClicks);
        }
        this.name = name;
        this.price = price;
        this.maxClicks = maxClicks;
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String describeEarnings() {
        return strategy.describe();
    }

    public void setStrategy(CookieStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public boolean isOwned() {
        return state.isOwned();
    }

    public boolean isActive() {
        return state.isActive();
    }

    public boolean hasClickLimit() {
        return maxClicks != UNLIMITED;
    }

    public int getMaxClicks() {
        return maxClicks;
    }

    public int getClicksUsed() {
        return clicksUsed;
    }

    public int getClicksLeft() {
        return hasClickLimit() ? maxClicks - clicksUsed : UNLIMITED;
    }

    // Events, handed to the current state. CookieJar calls these.

    boolean buy(Player player) {
        return state.buy(player);
    }

    boolean select() {
        return state.select();
    }

    boolean deselect() {
        return state.deselect();
    }

    boolean click(Player player) {
        return state.click(player);
    }

    // Used by the states.

    // Asks the strategy what this click is worth and pays it.
    void earn(Player player) {
        player.addDollars(strategy.dollarsFor(new Click(clicksUsed + 1, maxClicks)));
    }

    void recordClick() {
        clicksUsed++;
    }

    boolean isWornOut() {
        return hasClickLimit() && clicksUsed >= maxClicks;
    }

    void resetClicks() {
        clicksUsed = 0;
    }

    void goToUnboughtState() {
        state = unboughtState;
    }

    void goToBoughtState() {
        state = boughtState;
    }

    void goToActiveState() {
        state = activeState;
    }

}
