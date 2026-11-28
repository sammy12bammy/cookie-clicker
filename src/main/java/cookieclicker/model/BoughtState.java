package cookieclicker.model;

// Owned but not the one being clicked: it can only be selected.
class BoughtState implements CookieState {

    private final Cookie cookie;

    BoughtState(Cookie cookie) {
        this.cookie = cookie;
    }

    @Override
    public boolean buy(Player player) {
        return false;
    }

    @Override
    public boolean select() {
        cookie.goToActiveState();
        return true;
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
        return true;
    }

    @Override
    public boolean isActive() {
        return false;
    }

}
