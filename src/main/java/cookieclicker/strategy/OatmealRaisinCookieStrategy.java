package cookieclicker.strategy;

import cookieclicker.model.Player;

public class OatmealRaisinCookieStrategy implements CookieStrategy {

    private static final int DOLLARS = 2;

    @Override
    public void onClick(Player player) {
        player.addDollars(DOLLARS);
    }

}
