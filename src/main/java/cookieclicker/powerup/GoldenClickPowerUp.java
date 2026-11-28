package cookieclicker.powerup;

import cookieclicker.strategy.Click;
import cookieclicker.strategy.CookieStrategy;

// Every Nth click on the cookie is golden and pays a multiple of the usual amount
public class GoldenClickPowerUp extends PowerUpDecorator {

    private final int every;
    private final int factor;

    public GoldenClickPowerUp(CookieStrategy inner, int every, int factor) {
        super(inner);
        if (every <= 0) {
            throw new IllegalArgumentException("every must be positive: " + every);
        }
        this.every = every;
        this.factor = factor;
    }

    @Override
    public int dollarsFor(Click click) {
        int dollars = inner.dollarsFor(click);
        return click.number() % every == 0 ? dollars * factor : dollars;
    }

    @Override
    public String describeEffect() {
        return "x" + factor + " every " + every + "th click";
    }

}
