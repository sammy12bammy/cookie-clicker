package cookieclicker.model;

import java.util.ArrayList;
import java.util.List;

public class Player implements IPlayerView {

    private static final int BOOST_MULTIPLIER = 2;

    private final List<Cookie> ownedCookies = new ArrayList<>();
    private Cookie currentCookie;
    private int dollars;
    private int boostedClicksRemaining;
    private int currentClickMultiplier = 1;

    public List<Cookie> getOwnedCookies() {
        return List.copyOf(ownedCookies);
    }

    public boolean owns(Cookie cookie) {
        return ownedCookies.contains(cookie);
    }

    public void addCookie(Cookie cookie) {
        ownedCookies.add(cookie);
    }

    public Cookie getCurrentCookie() {
        return currentCookie;
    }

    public void setCurrentCookie(Cookie cookie) {
        if (!owns(cookie)) {
            throw new IllegalArgumentException("Player does not own " + cookie.getName());
        }
        currentCookie = cookie;
    }

    @Override
    public int getDollars() {
        return dollars;
    }

    //getting rid of current click multiplier and will incoperate it later with decorator pattern
    public void addDollars(int amount) {
        dollars += amount;
    }

    public void subtractDollars(int amount) {
        dollars = Math.max(0, dollars - amount);
    }

    public void beginClick() {
        if (boostedClicksRemaining > 0) {
            boostedClicksRemaining--;
            currentClickMultiplier = BOOST_MULTIPLIER;
        } else {
            currentClickMultiplier = 1;
        }
    }

    public void activateDoubleDollars(int clicks) {
        boostedClicksRemaining = clicks;
    }

    @Override
    public int getBoostedClicksRemaining() {
        return boostedClicksRemaining;
    }

}
