package cookieclicker.strategy;

// Slow burn: a small amount every click, plus a bonus for sticking with it.
public class OatmealRaisinCookieStrategy implements CookieStrategy {

    private static final int DOLLARS = 2;
    private static final int BONUS_EVERY = 10;
    private static final int BONUS = 10;

    @Override
    public int dollarsFor(Click click) {
        return click.number() % BONUS_EVERY == 0 ? DOLLARS + BONUS : DOLLARS;
    }

    @Override
    public String describe() {
        return "$" + DOLLARS + ", +$" + BONUS + " every " + BONUS_EVERY + "th click";
    }

}
