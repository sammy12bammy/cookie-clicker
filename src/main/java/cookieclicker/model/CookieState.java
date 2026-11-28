package cookieclicker.model;

// One method per event. A state ignores an event that does not apply to it and returns false.
interface CookieState {

    boolean buy(Player player);

    boolean select();

    boolean deselect();

    boolean click(Player player);

    boolean isOwned();

    boolean isActive();

}
