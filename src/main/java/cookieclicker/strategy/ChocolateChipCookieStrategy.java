package cookieclicker.strategy;

import java.util.Random;

// Lucky chunk: usually a fair amount, sometimes a big payout.
public class ChocolateChipCookieStrategy implements CookieStrategy {

    private static final int DOLLARS = 4;
    private static final int CHUNK_DOLLARS = 20;
    private static final double CHUNK_CHANCE = 0.20;

    private final Random random;

    public ChocolateChipCookieStrategy() {
        this(new Random());
    }

    // Tests pass a Random with a fixed result so the payout is predictable.
    public ChocolateChipCookieStrategy(Random random) {
        this.random = random;
    }

    @Override
    public int dollarsFor(Click click) {
        return random.nextDouble() < CHUNK_CHANCE ? CHUNK_DOLLARS : DOLLARS;
    }

    @Override
    public String describe() {
        return "$" + DOLLARS + ", " + Math.round(CHUNK_CHANCE * 100) + "% chance of $" + CHUNK_DOLLARS;
    }

}
