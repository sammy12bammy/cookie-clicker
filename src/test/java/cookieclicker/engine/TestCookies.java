package cookieclicker.engine;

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
}
