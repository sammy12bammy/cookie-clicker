package cookieclicker.engine;

import cookieclicker.strategy.ChocolateChipCookieStrategy;
import cookieclicker.strategy.CookieStrategy;
import cookieclicker.strategy.CookieStrategyFactory;

import java.util.Random;

final class TestCookies {

    private TestCookies() {
    }

    // A Random whose rolls always land on the given value, for strategies that use chance.
    static Random fixedRoll(double roll) {
        return new Random() {
            @Override
            public double nextDouble() {
                return roll;
            }
        };
    }

    static Random noChunks() {
        return fixedRoll(0.99);
    }

    // The real strategies, except Chocolate Chip never finds a chunk, so its payout is always $4.
    static CookieStrategyFactory noChunkStrategies() {
        return new CookieStrategyFactory() {
            @Override
            public CookieStrategy newChocolateChipStrategy() {
                return new ChocolateChipCookieStrategy(noChunks());
            }
        };
    }
}
