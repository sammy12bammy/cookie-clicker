package cookieclicker.model;

public class Player implements IPlayerView {

    private static final int BOOST_MULTIPLIER = 2;

    private int dollars;
    private int boostedClicksRemaining;
    private int currentClickMultiplier = 1;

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
