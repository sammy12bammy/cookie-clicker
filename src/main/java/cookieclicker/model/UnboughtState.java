package cookieclicker.model;

// In the jar but not owned: it can only be bought.
class UnboughtState implements CookieState {

    private final Cookie cookie;

    UnboughtState(Cookie cookie) {
        this.cookie = cookie;
    }

    @Override
    public boolean buy(Player player) {
        if (player.getDollars() < cookie.getPrice()) {
            return false;
        }
        player.subtractDollars(cookie.getPrice());
        cookie.resetClicks();
        cookie.goToActiveState();
        return true;
    }

    @Override
    public boolean select() {
        return false;
    }

    @Override
    public boolean deselect() {
        return false;
    }

    @Override
    public boolean click(Player player) {
        return false;
    }

    @Override
    public boolean isOwned() {
        return false;
    }

    @Override
    public boolean isActive() {
        return false;
    }

}
