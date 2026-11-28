package cookieclicker.model;

// The cookie being clicked. Each click earns through the strategy and wears the cookie down. Once it
// has used all its clicks it goes back to unbought and has to be bought again.
class ActiveState implements CookieState {

    private final Cookie cookie;

    ActiveState(Cookie cookie) {
        this.cookie = cookie;
    }

    @Override
    public boolean buy(Player player) {
        return false;
    }

    @Override
    public boolean select() {
        return false;
    }

    @Override
    public boolean deselect() {
        cookie.goToBoughtState();
        return true;
    }

    @Override
    public boolean click(Player player) {
        cookie.earn(player);
        cookie.recordClick();
        if (cookie.isWornOut()) {
            cookie.goToUnboughtState();
        }
        return true;
    }

    @Override
    public boolean isOwned() {
        return true;
    }

    @Override
    public boolean isActive() {
        return true;
    }

}
