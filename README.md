# Cookie Clicker

    Names: Lizze Ruff, Sam Balent
    Java Version: 25
    Build Tool: Gradle (wrapper included, 9.7.1)
    Test Coverage Screenshot: 
<img width="921" height="271" alt="Screenshot 2026-11-30 at 8 52 41 AM" src="https://github.com/user-attachments/assets/93d85a55-c222-47a2-8c50-5287b88e0537" />


## Overview

A Cookie Clicker style incremental game. The player starts with a Normal cookie and clicks it to earn
dollars, then spends those dollars on better cookies from the cookie jar. A cookie unlocks as soon as the
player has enough dollars for it. Only one cookie is in use at a time, and the player can switch between
any cookies they own. Every cookie except Normal wears out after a set number of clicks and goes back to
the jar, where it has to be bought again. When the cookie in use wears out, the player switches back to Normal.

| Cookie | Price | Click rule | Average per click | Wears out after |
|---|---:|---|---:|---:|
| Normal | Free | **Steady:** $1 every click | $1 | Never |
| Oatmeal Raisin | $25 | **Slow burn:** $2, plus $10 extra on every 10th click | $3 | 100 clicks |
| Chocolate Chip | $100 | **Lucky chunk:** $4, with a 20% chance of $20 instead | $7.20 | 150 clicks |
| Sugar | $500 | **Sugar rush:** $16 for the first half of its clicks, then $4 | $10 | 200 clicks |

The player can also buy power-ups for the cookie in use. Each one changes what that cookie's clicks earn,
and they stack in the order they were bought. A cookie holds at most 3 power-ups, and it loses all of
them when it wears out. Normal never wears out, so its power-ups last for the whole game.

| Power-up | Price | Effect |
|---|---:|---|
| Extra Butter | $30 | +$1 on every click |
| Double Bake | $150 | x2 on every click |
| Golden Sprinkles | $400 | x5 on every 5th click |

## Assumptions

These are guesses made while setting up the project. Change any that are wrong.

1. **Java 25** with a Gradle toolchain, matching the earlier homework (`hw8-stack-attack`).
2. **Swing** for the UI (no extra dependency), kept behind interfaces so the game logic can run headless in tests.

## Design Patterns

There are seven main patterns in the code used for game logic and UI

| Pattern | Where | Role |
|---|---|---|
| Strategy | `strategy/`, used by `model/Cookie` | What a click earns |
| Decorator | `powerup/`, wrapped around a cookie's strategy | Power-ups that change what a click earns |
| State | `model/CookieState` and its states, used by `model/Cookie` | What a cookie can do right now |
| Simple Factory | `factory/CookieFactory` and `strategy/CookieStrategyFactory`, used by `Game.GameBuilder` | Creating each kind of cookie and its strategy |
| Observer | `observer/`, fired from `engine/ObservableGame` | How the UI learns about changes |
| Builder | `engine/Game.GameBuilder` | Assembling a configured game |
| Singleton | `observer/EventBus` | One shared event bus |

### Strategy

Each cookie has its own `CookieStrategy` (`NormalCookieStrategy`, `OatmealRaisinCookieStrategy`, `ChocolateChipCookieStrategy` and `SugarCookieStrategy`) that decides how much a click earns through `dollarsFor(Click)`. `Cookie.earn()` just asks its strategy for the amount, so it doesn't care which cookie it is. Adding a new click rule only means adding a new strategy class.

### Decorator

Power-ups in the `powerup` package extend `PowerUpDecorator`, which implements `CookieStrategy` and wraps the cookie's current strategy, so buying one adds another layer on top (`strategy = powerUp.wrap(strategy)`). Each layer changes the amount from the one inside it, so order matters: Normal + Extra Butter + Double Bake pays ($1 + $1) x2 = $4, but the other way around pays $3. This way we didn't need a class for every combo of cookie and power-up.

### State

Each `Cookie` is in an `UnboughtState`, `BoughtState` or `ActiveState`, and `CookieJar` sends it `buy`, `select`, `deselect` and `click` events that each state handles or ignores. A cookie counts its own clicks (like the gumball machine example) and goes back to Unbought when it wears out. This gets rid of `if` checks everywhere for whether a cookie is owned or active.

### Observer

`ObservableGame` extends `Game` and posts events like `COOKIE_CLICKED`, `DOLLARS_CHANGED` and `COOKIE_PURCHASED` through the `EventBus` to any `IGameObserver` that signed up for them. The Swing window is an observer, so the game logic never touches the UI. This is based on the observer setup from homework 8.

### Singleton

`EventBus.getInstance()` has a private constructor so every game and observer uses the same bus. The downside is the bus keeps state between tests, so the tests call `detachAll()` before and after each one.

### Builder

`Game.GameBuilder` builds a game with calls like `new Game.GameBuilder().withDefaultCookies().withObserver(o).build()`, and every `with...` call is optional. If you don't add any observers you get a plain `Game`, otherwise you get an `ObservableGame`. This is easier than having a bunch of constructors.

### Simple Factory

`CookieFactory` takes a `CookieStrategyFactory` and uses the `CookieType` enum (price and click limit) to build cookies, so `create(CookieType.SUGAR)` gives you a new Sugar cookie. Before this `GameBuilder` had to know every cookie's details, and passing in the strategy factory like in Polymorphia makes testing easier.
