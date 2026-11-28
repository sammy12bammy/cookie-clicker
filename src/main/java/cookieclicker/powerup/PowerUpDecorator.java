package cookieclicker.powerup;

import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;

import java.util.Objects;

public abstract class PowerUpDecorator implements CookieStrategy {

    protected final CookieStrategy inner;

    protected PowerUpDecorator(CookieStrategy inner) {
        this.inner = Objects.requireNonNull(inner, "inner");
    }

    @Override
    public int dollarsFor(Click click) {
        return inner.dollarsFor(click);
    }

    @Override
    public final String describe() {
        return inner.describe() + ", " + describeEffect();
    }

    public abstract String describeEffect();

}
