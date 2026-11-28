package cookieclicker.strategy;


public class CookieStrategyFactory {

    public CookieStrategy newNormalStrategy() {
        return new NormalCookieStrategy();
    }

    public CookieStrategy newOatmealRaisinStrategy() {
        return new OatmealRaisinCookieStrategy();
    }

    public CookieStrategy newChocolateChipStrategy() {
        return new ChocolateChipCookieStrategy();
    }

    public CookieStrategy newSugarStrategy() {
        return new SugarCookieStrategy();
    }
}
