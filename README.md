# Cookie Clicker

    Names: Lizze Ruff, Sam Balent
    Java Version: 25
    Build Tool: Gradle (wrapper included, 9.7.1)
    Test Coverage Screenshot: 
<img width="921" height="271" alt="Screenshot 2026-11-30 at 8 52 41 AM" src="https://github.com/user-attachments/assets/93d85a55-c222-47a2-8c50-5287b88e0537" />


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
3. **No persistence** in the first iteration. Saving and loading is a stretch goal.
4. **Currency is whole or fractional cookies**: `TBD` (`double` vs `BigDecimal`).
5. **Balance numbers** are placeholders. Each cookie's price and click limit live in `CookieType`; what a click earns lives in that cookie's strategy class. Power-up prices and effects live in `PowerUpType`, and the cap is `Cookie.MAX_POWER_UPS`.
6. **Logging** uses SLF4J/Logback, as in earlier homeworks.
7. Libraries carried over from Polymorphia (`GameObserverSPI`, `freetts`) are present but **commented out** in `build.gradle`. They are only needed if we reuse the observer SPI or add speech.

## Design Patterns (rubric: at least 3, with where and how)

Seven patterns are in the code today, plus two Simple Factories for creating cookies and their strategies.

| Pattern | Where | Role |
|---|---|---|
| Strategy | `strategy/`, used by `model/Cookie` | What a click earns |
| Decorator | `powerup/`, wrapped around a cookie's strategy | Power-ups that change what a click earns |
| State | `model/CookieState` and its states, used by `model/Cookie` | What a cookie can do right now |
| Observer | `observer/`, fired from `engine/ObservableGame` | How the UI learns about changes |
| Singleton | `observer/EventBus` | One shared event bus |
| Builder | `engine/Game.GameBuilder` | Assembling a configured game |
| Simple Factory | `factory/CookieFactory` and `strategy/CookieStrategyFactory`, used by `Game.GameBuilder` | Creating each kind of cookie and its strategy |
| Factory Method via SPI | `observer/IGameObserverProvider` | Plugging in the UI without naming it |

### Strategy

* **Where:** `CookieStrategy` is the interface, with `NormalCookieStrategy`, `OatmealRaisinCookieStrategy`, `ChocolateChipCookieStrategy` and `SugarCookieStrategy`. `Cookie` holds one.
* **How:** the interface has two methods. `dollarsFor(Click)` works out what one click earns, and `describe()` explains the rule for the cookie jar. `Click` tells the strategy which click this is for the cookie and how many clicks the cookie lasts. `Cookie.earn(player)` asks the strategy for the amount and adds it to the player, knowing nothing about the concrete class. Each strategy is a different rule, not just a different number:
  * **Steady** (Normal) always pays $1.
  * **Slow burn** (Oatmeal Raisin) counts clicks and pays a bonus on every 10th one.
  * **Lucky chunk** (Chocolate Chip) rolls a `Random`, which is passed in so tests can fix the roll.
  * **Sugar rush** (Sugar) looks at how far through its life the cookie is and pays less once it is halfway worn out.
* **Why:** a new click rule is a new strategy class, with no change to `Cookie`, `Game` or the UI. The strategy is passed in through the constructor, and `Game.changeStrategy` swaps it while the game runs (through the jar, like every other change to a cookie). Strategies return an amount rather than paying the player themselves, so the power-up decorators below can wrap any strategy and change what it returns.

### Decorator

* **Where:** `PowerUpDecorator` is the abstract decorator. It implements `CookieStrategy` and holds the `CookieStrategy` it wraps. The concrete decorators are `FlatBonusPowerUp`, `MultiplierPowerUp` and `GoldenClickPowerUp`. `PowerUpType` lists the power-ups the player can buy, with their prices, and `wrap(strategy)` builds the matching decorator. All of these are in the `powerup` package.
* **How:** `Cookie` keeps its own base strategy and a list of the power-ups it holds. Buying a power-up (`Game.buyPowerUp`, which goes through `CookieJar` to the cookie) pays the price and wraps the cookie's current strategy in one more layer: `strategy = powerUp.wrap(strategy)`. `Cookie.earn` still calls `strategy.dollarsFor(click)` and cannot tell how many layers there are. Each layer asks the one inside it for an amount and changes it, so a Normal cookie with Extra Butter and then Double Bake pays ($1 + $1) x2 = $4. `describe()` works the same way, so the jar shows `$1 every click, +$1, x2`.
  * **Extra Butter** (`FlatBonusPowerUp`) adds a fixed amount.
  * **Double Bake** (`MultiplierPowerUp`) multiplies the amount.
  * **Golden Sprinkles** (`GoldenClickPowerUp`) reads `Click.number()` and multiplies only every 5th click, which shows a decorator can react to the click as well as change the amount.
* **Rules:**
  * The order power-ups are bought in matters: Double Bake then Extra Butter pays $1 x2 + $1 = $3. That is how decorators compose, and it is kept on purpose.
  * A cookie must be owned to take a power-up, and holds at most `Cookie.MAX_POWER_UPS` (3). The same power-up can be bought more than once.
  * When a cookie wears out, `ActiveState` calls `clearPowerUps()`, which puts the base strategy back before the cookie returns to Unbought. Buying it again starts with no power-ups.
  * `Cookie.setStrategy` and `Cookie.buyPowerUp` are package-private, so code outside the `model` package goes through `CookieJar` and cannot strip or skip power-ups. Changing a cookie's strategy keeps its power-ups and wraps them around the new rule.
* **Why:** each power-up is one small class, and they combine in any order and any number without a class for every combination (no `DoubleButteredOatmealStrategy`). The existing strategies, `Cookie.earn` and the states did not change.
* **Decorator vs Strategy:** both implement `CookieStrategy`. A strategy is the cookie's own click rule, and only one is in use. A decorator adds to whatever rule it wraps, and several can be stacked on one cookie.

### State

* **Where:** `CookieState` is the interface, with `UnboughtState`, `BoughtState` and `ActiveState`, all in the `model` package. `Cookie` is the context: it creates one of each state, keeps the current one, and hands every event to it. `CookieJar` is the only class that sends those events.
* **How:** the interface has one method per event: `buy`, `select`, `deselect` and `click`. Each state handles the events that make sense for it and ignores the rest by returning `false`, so there are no `if` checks on ownership in `Game` or the UI.

  | Event | Unbought | Bought | Active |
  |---|---|---|---|
  | `buy` | Pays the price, resets the clicks, goes to Active | Ignored | Ignored |
  | `select` | Ignored | Goes to Active | Ignored |
  | `deselect` | Ignored | Ignored | Goes to Bought |
  | `click` | Ignored | Ignored | Earns through the strategy and counts the click. On the last allowed click it goes back to Unbought |

  Each cookie counts its own clicks, the way the gumball machine counts its gumballs, and its limit is set in its constructor (`Cookie.UNLIMITED` for Normal). Switching cookies keeps the count, and buying again resets it. `CookieJar` makes sure only one cookie is Active, and when the Active one wears out it selects the first cookie again.
* **Why:** the states replace scattered checks on whether a cookie is owned or in use, and the player's owned and current cookies are worked out from the states, so there is only one record to keep right. The events and the methods the states use to change a cookie (`goToActiveState()`, `recordClick()` and so on) are package-private, so code outside the `model` package cannot skip the state machine or end up with two active cookies. A new rule, such as a stale stage before a cookie wears out, is a new state class wired into `Cookie`.
* **State vs Strategy:** they have the same structure but different jobs. The strategy is chosen once and decides how much a click earns. The state changes as the cookie is bought, used and worn out, and decides whether a click happens at all.

### Observer

* **Where:** `IGameObserver` (observer) and `IGameSubject` (subject), with `EventBus` keeping the observer lists. `ObservableGame` extends `Game` and posts the events.
* **How:** after a click on the active cookie, `ObservableGame` posts `COOKIE_CLICKED` (with what the click earned) and `DOLLARS_CHANGED`, and a click the cookie's state ignores posts nothing. If that click wears the cookie out, it also posts `COOKIE_WORN_OUT` and `CURRENT_COOKIE_CHANGED`. A strategy swap posts `STRATEGY_CHANGED`. Buying a power-up posts `POWER_UP_PURCHASED` (with the cookie's new click rule) and `DOLLARS_CHANGED`. Buying a cookie posts `COOKIE_PURCHASED`, `DOLLARS_CHANGED` and `CURRENT_COOKIE_CHANGED`, and choosing a different cookie posts `CURRENT_COOKIE_CHANGED`. Observers can subscribe to chosen event types or to `ALL`. They receive a status message. A read-only observer can read the player through `IPlayerView`. The Swing window receives the `Game` instead, because its buttons need to buy, select, click and power up cookies; it can still only change cookies through `Game`, which goes through the jar.
* **Why:** the game logic never imports the UI. A Swing view, a logger or a test recorder all attach the same way. The design follows the observer setup from homework 8.

### Singleton

* **Where:** `EventBus.getInstance()`, with a private constructor.
* **How:** every game and observer talks to the same bus, so an observer attached anywhere hears events from any `ObservableGame`.
* **Trade-off:** a shared instance carries state between tests, so tests call `EventBus.getInstance().detachAll()` before and after each run. `ObservableGame` also accepts a bus through its constructor, so it still depends only on the instance it was given.

### Builder

* **Where:** `Game.GameBuilder`.
* **How:** `new Game.GameBuilder().withDefaultCookies().withObserver(o).build()`. Every `with...` call is optional. If nothing observer-related is requested, `build()` returns a plain `Game`. Otherwise it returns an `ObservableGame` wired to the event bus and any observers.
* **Why:** a game has several independent options (player, cookies, bus, observers, SPI discovery). A builder avoids a pile of constructor overloads, and callers only see the `Game` type.

### Simple Factory

* **Where:** `CookieFactory` with the `CookieType` enum, and `CookieStrategyFactory`. This follows Polymorphia, where `CharacterFactory` was given a `StrategyFactory`.
* **How:** `CookieStrategyFactory` has one method per strategy, such as `newChocolateChipStrategy()`. `CookieFactory` is given one in its constructor: `new CookieFactory(new CookieStrategyFactory())`. `create(CookieType.SUGAR)` returns a new, unbought Sugar cookie with its price and click limit from `CookieType` and its strategy from the strategy factory, and `createAll()` returns one of each in jar order for `GameBuilder.withDefaultCookies()`.
* **Why:** `GameBuilder` used to know every strategy class, price and click limit. Now `CookieType` holds the numbers, `CookieStrategyFactory` knows the strategy classes, and `CookieFactory` puts a cookie together. Because the strategy factory is passed in, a test can hand `CookieFactory` a subclass, for example one whose Chocolate Chip never finds a chunk, and still build real cookies. The `switch` has no `default`, so a new `CookieType` without a strategy does not compile.
* **Note:** this is the Simple Factory idiom, not the GoF Factory Method. The Factory Method in this project is the SPI provider below.

### Factory Method via SPI

* **Where:** `IGameObserverProvider.create(IServiceContext)`, discovered by `ObservableGame.attachObserversFoundViaSPI()` with `ServiceLoader`.
* **How:** `gameobservers.cookieviewer.CookieObserverProvider` implements `IGameObserverProvider` and is listed in `META-INF/services/cookieclicker.observer.IGameObserverProvider`. The game hands each provider an `IServiceContext` containing the `IPlayerSubject`, `IGameSubject` and `Game`. The provider builds its observer from that, and the Swing window uses the `Game` so its buttons can click cookies.
* **Why:** the engine creates observers without referencing a concrete UI class, so the UI can be added or removed without editing the engine.

## Libraries

| Library | Purpose |
|---|---|
| `logback-classic` | Logging |
| JUnit 5 (`jupiter`, `platform-suite`) | Unit tests |
| Mockito | Fake collaborators when testing injected dependencies |
| Cucumber (`java`, `picocontainer`, `junit-platform-engine`) | BDD tests |

## Build and Run

```bash
./gradlew build     # compile and run tests
./gradlew test      # tests only
./gradlew run       # needs cookieclicker.CookieClicker to exist
```

## Team Notes

`TBD`
