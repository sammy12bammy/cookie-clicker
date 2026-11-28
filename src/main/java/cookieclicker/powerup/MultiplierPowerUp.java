package cookieclicker.powerup;

import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;

public class MultiplierPowerUp extends PowerUpDecorator {

    private final int factor;

    public MultiplierPowerUp(CookieStrategy inner, int factor) {
        super(inner);
        this.factor = factor;
    }

    @Override
    public int dollarsFor(Click click) {
        return inner.dollarsFor(click) * factor;
    }

    @Override
    public String describeEffect() {
        return "x" + factor;
    }

}
