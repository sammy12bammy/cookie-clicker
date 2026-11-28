package cookieclicker.engine;

import cookieclicker.model.Cookie;
import cookieclicker.model.IPlayerView;
import cookieclicker.model.Player;
import cookieclicker.observer.EventBus;
import cookieclicker.observer.EventType;
import cookieclicker.observer.IGameObserver;
import cookieclicker.observer.IGameObserverProvider;
import cookieclicker.observer.IGameSubject;
import cookieclicker.observer.IMutableServiceContext;
import cookieclicker.observer.IPlayerSubject;
import cookieclicker.observer.SimpleServiceContext;
import cookieclicker.powerup.PowerUpType;
import cookieclicker.strategy.CookieStrategy;

import java.util.List;
import java.util.ServiceLoader;

public class ObservableGame extends Game implements IGameSubject, IPlayerSubject {

    private final EventBus eventBus;

    public ObservableGame(Player player, EventBus eventBus, List<Cookie> cookies) {
        super(player, cookies);
        this.eventBus = eventBus;
    }

    public ObservableGame(Player player, EventBus eventBus) {
        this(player, eventBus, List.of());
    }

    public ObservableGame(Player player) {
        this(player, EventBus.getInstance());
    }

    @Override
    public void attach(IGameObserver observer) {
        eventBus.attach(observer);
    }

    @Override
    public void attach(IGameObserver observer, List<EventType> events) {
        eventBus.attach(observer, events);
    }

    @Override
    public void detach(IGameObserver observer) {
        eventBus.detach(observer);
    }

    @Override
    public IPlayerView getPlayerView() {
        return getPlayer();
    }

    @Override
    public boolean clickCookie(Cookie cookie) {
        int dollarsBefore = getPlayer().getDollars();
        boolean wasOwned = cookie.isOwned();

        if (!super.clickCookie(cookie)) {
            return false;
        }

        int earned = getPlayer().getDollars() - dollarsBefore;
        eventBus.postEvent(EventType.COOKIE_CLICKED, "Clicked " + cookie.getName() + " cookie (+$" + earned + ")");
        if (earned != 0) {
            eventBus.postEvent(EventType.DOLLARS_CHANGED, "Dollars: " + getPlayer().getDollars());
        }
        if (wasOwned && !cookie.isOwned()) {
            eventBus.postEvent(EventType.COOKIE_WORN_OUT,
                    cookie.getName() + " cookie wore out. Buy it again to keep using it");
            Cookie current = getCurrentCookie();
            if (current != null) {
                eventBus.postEvent(EventType.CURRENT_COOKIE_CHANGED, "Current cookie: " + current.getName());
            }
        }
        return true;
    }

    @Override
    public boolean buyCookie(Cookie cookie) {
        boolean bought = super.buyCookie(cookie);
        if (bought) {
            eventBus.postEvent(EventType.COOKIE_PURCHASED, "Bought " + cookie.getName() + " for $" + cookie.getPrice());
            eventBus.postEvent(EventType.DOLLARS_CHANGED, "Dollars: " + getPlayer().getDollars());
            eventBus.postEvent(EventType.CURRENT_COOKIE_CHANGED, "Current cookie: " + cookie.getName());
        }
        return bought;
    }

    @Override
    public boolean selectCookie(Cookie cookie) {
        Cookie before = getCurrentCookie();
        boolean selected = super.selectCookie(cookie);
        if (selected && cookie != before) {
            eventBus.postEvent(EventType.CURRENT_COOKIE_CHANGED, "Current cookie: " + cookie.getName());
        }
        return selected;
    }

    @Override
    public boolean changeStrategy(Cookie cookie, CookieStrategy strategy) {
        boolean changed = super.changeStrategy(cookie, strategy);
        if (changed) {
            eventBus.postEvent(EventType.STRATEGY_CHANGED,
                    cookie.getName() + " cookie now uses " + strategy.getClass().getSimpleName());
        }
        return changed;
    }

    @Override
    public boolean buyPowerUp(Cookie cookie, PowerUpType powerUp) {
        boolean bought = super.buyPowerUp(cookie, powerUp);
        if (bought) {
            eventBus.postEvent(EventType.POWER_UP_PURCHASED, "Bought " + powerUp.getDisplayName() + " for "
                    + cookie.getName() + " for $" + powerUp.getPrice() + " (now " + cookie.describeEarnings() + ")");
            eventBus.postEvent(EventType.DOLLARS_CHANGED, "Dollars: " + getPlayer().getDollars());
        }
        return bought;
    }

    public void attachObserversFoundViaSPI() {
        IMutableServiceContext context = new SimpleServiceContext();
        context.register(IPlayerSubject.class, this);
        context.register(IGameSubject.class, this);
        context.register(Game.class, this);
        for (IGameObserverProvider provider : ServiceLoader.load(IGameObserverProvider.class)) {
            attach(provider.create(context));
        }
    }

}
