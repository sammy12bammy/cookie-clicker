package cookieclicker.factory;

import cookieclicker.model.Cookie;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.CookieStrategyFactory;

import java.util.Arrays;
import java.util.List;

// The one place that knows how to build each kind of cookie. Callers name a CookieType and get back a
// new, unbought Cookie with its price and click limit from the type, and its strategy from the
// CookieStrategyFactory this factory was given.
public class CookieFactory {

    private final CookieStrategyFactory strategyFactory;

    public CookieFactory(CookieStrategyFactory strategyFactory) {
        this.strategyFactory = strategyFactory;
    }

    public Cookie create(CookieType type) {
        return new Cookie(type.getDisplayName(), strategyFor(type), type.getPrice(), type.getMaxClicks());
    }

    // One of every cookie, in jar order.
    public List<Cookie> createAll() {
        return Arrays.stream(CookieType.values()).map(this::create).toList();
    }

    // The switch has no default, so adding a CookieType without a strategy does not compile.
    private CookieStrategy strategyFor(CookieType type) {
        return switch (type) {
            case NORMAL -> strategyFactory.newNormalStrategy();
            case OATMEAL_RAISIN -> strategyFactory.newOatmealRaisinStrategy();
            case CHOCOLATE_CHIP -> strategyFactory.newChocolateChipStrategy();
            case SUGAR -> strategyFactory.newSugarStrategy();
        };
    }
}
