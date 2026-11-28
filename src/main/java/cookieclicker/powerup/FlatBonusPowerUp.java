package cookieclicker.powerup;

import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;

public class FlatBonusPowerUp extends PowerUpDecorator {

    private final int bonus;

    public FlatBonusPowerUp(CookieStrategy inner, int bonus) {
        super(inner);
        this.bonus = bonus;
    }

    @Override
    public int dollarsFor(Click click) {
        return inner.dollarsFor(click) + bonus;
    }

    @Override
    public String describeEffect() {
        return "+$" + bonus;
    }

}
