package cookieclicker.strategy;

// Sugar rush: pays big while the cookie is fresh, then crashes for the second half of its life.
// A sugar cookie with no click limit never crashes.
public class SugarCookieStrategy implements CookieStrategy {

    private static final int RUSH_DOLLARS = 16;
    private static final int CRASH_DOLLARS = 4;

    @Override
    public int dollarsFor(Click click) {
        boolean inRush = click.isUnlimited() || click.number() <= click.maxClicks() / 2;
        return inRush ? RUSH_DOLLARS : CRASH_DOLLARS;
    }

    @Override
    public String describe() {
        return "$" + RUSH_DOLLARS + " for half its clicks, then $" + CRASH_DOLLARS;
    }

}
