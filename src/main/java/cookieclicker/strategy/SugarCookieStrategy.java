package cookieclicker.strategy;

import cookieclicker.model.Player;

public class SugarCookieStrategy implements CookieStrategy {

    private static final int DOLLARS = 8;

    @Override
    public void onClick(Player player) {
        player.addDollars(DOLLARS);
    }

}
