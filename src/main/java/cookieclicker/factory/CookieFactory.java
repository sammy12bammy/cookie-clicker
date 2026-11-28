package cookieclicker.factory;

import cookieclicker.model.Cookie;
import cookieclicker.strategy.ChocolateChipCookieStrategy;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.NormalCookieStrategy;
import cookieclicker.strategy.OatmealRaisinCookieStrategy;
import cookieclicker.strategy.SugarCookieStrategy;

import java.util.Arrays;
import java.util.List;


public final class CookieFactory {

    private CookieFactory() {
    }

    public static Cookie create(CookieType type) {
        return new Cookie(type.getDisplayName(), strategyFor(type), type.getPrice(), type.getMaxClicks());
    }

    public static List<Cookie> createAll() {
        return Arrays.stream(CookieType.values()).map(CookieFactory::create).toList();
    }

    private static CookieStrategy strategyFor(CookieType type) {
        return switch (type) {
            case NORMAL -> new NormalCookieStrategy();
            case OATMEAL_RAISIN -> new OatmealRaisinCookieStrategy();
            case CHOCOLATE_CHIP -> new ChocolateChipCookieStrategy();
            case SUGAR -> new SugarCookieStrategy();
        };
    }
}
