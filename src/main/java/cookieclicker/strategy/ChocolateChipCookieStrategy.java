package cookieclicker.strategy;

import cookieclicker.model.Player;

public class ChocolateChipCookieStrategy implements CookieStrategy {

    private static final int DOLLARS = 1;

    @Override
    public void onClick(Player player) {
        player.addDollars(DOLLARS);
    }

}
