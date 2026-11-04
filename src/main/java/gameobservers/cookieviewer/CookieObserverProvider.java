package gameobservers.cookieviewer;

import cookieclicker.engine.Game;
import cookieclicker.observer.IGameObserver;
import cookieclicker.observer.IGameObserverProvider;
import cookieclicker.observer.IServiceContext;

public class CookieObserverProvider implements IGameObserverProvider {

    @Override
    public IGameObserver create(IServiceContext context) {
        return new CookieObserver(context.get(Game.class).orElseThrow());
    }
}
