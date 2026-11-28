package cookieclicker.strategy;

// Steady: the same amount every click.
public class NormalCookieStrategy implements CookieStrategy {

    private static final int DOLLARS = 1;

    @Override
    public int dollarsFor(Click click) {
        return DOLLARS;
    }

    @Override
    public String describe() {
        return "$" + DOLLARS + " every click";
    }

}
