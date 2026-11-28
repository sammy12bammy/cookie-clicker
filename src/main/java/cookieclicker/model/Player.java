package cookieclicker.model;

public class Player implements IPlayerView {

    private int dollars;

    @Override
    public int getDollars() {
        return dollars;
    }

    public void addDollars(int amount) {
        dollars += amount;
    }

    public void subtractDollars(int amount) {
        dollars = Math.max(0, dollars - amount);
    }

}
