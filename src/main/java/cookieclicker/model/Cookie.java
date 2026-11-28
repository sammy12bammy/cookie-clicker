package cookieclicker.model;

import cookieclicker.powerup.PowerUpType;
import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Cookie {

    public static final int UNLIMITED = -1;
    public static final int MAX_POWER_UPS = 3;

    private final String name;
    private final int price;
    private final int maxClicks;
    private CookieStrategy baseStrategy;
    private final List<PowerUpType> powerUps = new ArrayList<>();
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
        this.baseStrategy = Objects.requireNonNull(strategy, "strategy");
        this.strategy = baseStrategy;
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

    public List<PowerUpType> getPowerUps() {
        return List.copyOf(powerUps);
    }

    public boolean canTakePowerUp() {
        return isOwned() && powerUps.size() < MAX_POWER_UPS;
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
    void setStrategy(CookieStrategy strategy) {
        baseStrategy = Objects.requireNonNull(strategy, "strategy");
        CookieStrategy wrapped = baseStrategy;
        for (PowerUpType powerUp : powerUps) {
            wrapped = powerUp.wrap(wrapped);
        }
        this.strategy = wrapped;
    }

    boolean buyPowerUp(PowerUpType powerUp, Player player) {
        if (!canTakePowerUp() || player.getDollars() < powerUp.getPrice()) {
            return false;
        }
        player.subtractDollars(powerUp.getPrice());
        powerUps.add(powerUp);
        strategy = powerUp.wrap(strategy);
        return true;
    }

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

    void clearPowerUps() {
        powerUps.clear();
        strategy = baseStrategy;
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
