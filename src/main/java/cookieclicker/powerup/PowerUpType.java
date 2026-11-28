package cookieclicker.powerup;

import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.NormalCookieStrategy;

public enum PowerUpType {

    EXTRA_BUTTER("Extra Butter", 30),
    DOUBLE_BAKE("Double Bake", 150),
    GOLDEN_SPRINKLES("Golden Sprinkles", 400);

    private static final CookieStrategy ANY_STRATEGY = new NormalCookieStrategy();

    private final String displayName;
    private final int price;

    PowerUpType(String displayName, int price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPrice() {
        return price;
    }

    public PowerUpDecorator wrap(CookieStrategy strategy) {
        return switch (this) {
            case EXTRA_BUTTER -> new FlatBonusPowerUp(strategy, 1);
            case DOUBLE_BAKE -> new MultiplierPowerUp(strategy, 2);
            case GOLDEN_SPRINKLES -> new GoldenClickPowerUp(strategy, 5, 5);
        };
    }

    public String describeEffect() {
        return wrap(ANY_STRATEGY).describeEffect();
    }

}
