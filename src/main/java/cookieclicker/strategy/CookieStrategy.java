package cookieclicker.strategy;

// Decides what one click earns. Strategies only work out the amount; Cookie adds it to the player, so a
// decorator can later wrap any strategy and change what it returns.
public interface CookieStrategy {

    int dollarsFor(Click click);

    String describe();

}
